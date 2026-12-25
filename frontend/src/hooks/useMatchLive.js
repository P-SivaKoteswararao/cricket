import { useCallback, useEffect, useRef, useState } from 'react';
import { matchApi } from '../api/matchApi';
import { chatApi } from '../api/chatApi';
import { leaderboardApi } from '../api/leaderboardApi';
import { predictionApi } from '../api/predictionApi';
import { MatchWebSocketClient } from '../websocket/matchWebSocket';
import { extractApiError } from '../utils/formatters';

/**
 * Coordinates REST hydration + live WebSocket updates + seq-based replay
 * for a given matchId.
 */
export function useMatchLive(matchId, isAuthenticated) {
  const [detail, setDetail] = useState(null);
  const [balls, setBalls] = useState([]);
  const [chatMessages, setChatMessages] = useState([]);
  const [leaderboard, setLeaderboard] = useState(null);
  const [predictionCtx, setPredictionCtx] = useState(null);
  const [wsStatus, setWsStatus] = useState('connecting');
  const [replayedCount, setReplayedCount] = useState(0);
  const [lastBallAlert, setLastBallAlert] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const wsRef = useRef(null);
  const detailRef = useRef(null);
  detailRef.current = detail;

  const refreshScorecardAndOvers = useCallback(async () => {
    try {
      const updated = await matchApi.getDetail(matchId);
      setDetail(updated);
    } catch {
      // keep existing UI state on transient hiccup
    }
  }, [matchId]);

  const refreshLeaderboard = useCallback(async () => {
    try {
      const data = await leaderboardApi.get(25);
      setLeaderboard(data);
    } catch {
      // ignore
    }
  }, []);

  const refreshPredictionContext = useCallback(async () => {
    try {
      const data = await predictionApi.getUpcoming(matchId);
      setPredictionCtx(data);
    } catch {
      // ignore
    }
  }, [matchId]);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError(null);
    setBalls([]);
    setReplayedCount(0);

    async function hydrateAndConnect() {
      try {
        const [detailRes, chatRes, lbRes, predRes] = await Promise.all([
          matchApi.getDetail(matchId),
          chatApi.getHistory(matchId, 80).catch(() => []),
          leaderboardApi.get(25).catch(() => null),
          predictionApi.getUpcoming(matchId).catch(() => null),
        ]);

        if (!active) return;
        setDetail(detailRes);
        setBalls(detailRes.recentBalls || []);
        setChatMessages(chatRes || []);
        setLeaderboard(lbRes);
        setPredictionCtx(predRes);

        const initialSeq = detailRes.match?.lastSeq || 0;
        const client = new MatchWebSocketClient(matchId, initialSeq);
        wsRef.current = client;

        // Pre-seed seen sequence numbers from initial REST load
        (detailRes.recentBalls || []).forEach((b) => {
          if (typeof b.seq === 'number') client.seenSeqs.add(b.seq);
        });

        client.onStatus((status) => {
          if (active) setWsStatus(status);
        });

        client.onMessage((msg) => {
          if (!active) return;

          if (msg.type === 'REPLAY_COMPLETE') {
            if (msg.payload?.replayedCount > 0) {
              setReplayedCount(msg.payload.replayedCount);
              refreshScorecardAndOvers();
            }
            return;
          }

          if (msg.type === 'BALL' && msg.payload?.ball) {
            const incomingBall = msg.payload.ball;
            setBalls((prev) => {
              if (prev.some((b) => b.seq === incomingBall.seq)) return prev;
              return [incomingBall, ...prev].slice(0, 120);
            });

            if (msg.payload.match) {
              setDetail((prev) =>
                prev
                  ? {
                      ...prev,
                      match: msg.payload.match,
                      partnershipRuns: msg.payload.partnershipRuns ?? prev.partnershipRuns,
                      partnershipBalls: msg.payload.partnershipBalls ?? prev.partnershipBalls,
                      currentOverRuns: msg.payload.currentOverRuns ?? prev.currentOverRuns,
                      currentOverLegalBalls: msg.payload.currentOverLegalBalls ?? prev.currentOverLegalBalls,
                      totalFours: msg.payload.totalFours ?? prev.totalFours,
                      totalSixes: msg.payload.totalSixes ?? prev.totalSixes,
                      extrasTotal: msg.payload.extrasTotal ?? prev.extrasTotal,
                    }
                  : prev
              );
            }

            if (!msg.replayed) {
              setLastBallAlert(incomingBall);
            }

            // Refresh batter/bowler figures & over summaries cleanly
            refreshScorecardAndOvers();
            if (incomingBall.overCompleted || incomingBall.inningsCompleted) {
              refreshPredictionContext();
            }
            return;
          }

          if (msg.type === 'BALL_COMMENTARY' && msg.payload?.seq) {
            setBalls((prev) =>
              prev.map((b) =>
                b.seq === msg.payload.seq
                  ? {
                      ...b,
                      aiCommentary: msg.payload.aiCommentary,
                      commentaryStatus: msg.payload.commentaryStatus,
                    }
                  : b
              )
            );
            return;
          }

          if (msg.type === 'CHAT_MESSAGE' && msg.payload) {
            setChatMessages((prev) => {
              if (prev.some((m) => m.id === msg.payload.id)) return prev;
              return [...prev, msg.payload].slice(-120);
            });
            return;
          }

          if (msg.type === 'LEADERBOARD_UPDATE' && msg.payload) {
            setLeaderboard(msg.payload);
            refreshPredictionContext();
            return;
          }

          if (msg.type === 'PREDICTION_LOCKED' || msg.type === 'PREDICTION_SETTLED') {
            refreshPredictionContext();
            return;
          }

          if (msg.type === 'MATCH_STATUS' && msg.payload?.match) {
            refreshScorecardAndOvers();
            refreshPredictionContext();
          }
        });

        client.connect();
      } catch (err) {
        if (active) setError(extractApiError(err, 'Unable to load match data.'));
      } finally {
        if (active) setLoading(false);
      }
    }

    hydrateAndConnect();

    return () => {
      active = false;
      if (wsRef.current) {
        wsRef.current.disconnect();
        wsRef.current = null;
      }
    };
  }, [matchId, isAuthenticated, refreshScorecardAndOvers, refreshLeaderboard, refreshPredictionContext]);

  return {
    detail,
    balls,
    chatMessages,
    setChatMessages,
    leaderboard,
    predictionCtx,
    setPredictionCtx,
    wsStatus,
    replayedCount,
    lastBallAlert,
    loading,
    error,
    refreshScorecardAndOvers,
    refreshLeaderboard,
    refreshPredictionContext,
  };
}
