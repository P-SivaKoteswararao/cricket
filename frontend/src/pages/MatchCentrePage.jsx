import { useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useMatchLive } from '../hooks/useMatchLive';
import LiveScoreboardHeader from '../components/scoreboard/LiveScoreboardHeader';
import MatchOverviewTab from '../components/overview/MatchOverviewTab';
import CommentaryFeed from '../components/commentary/CommentaryFeed';
import ScorecardView from '../components/scorecard/ScorecardView';
import PredictionPanel from '../components/predictions/PredictionPanel';
import LeaderboardView from '../components/leaderboard/LeaderboardView';
import FanChatPanel from '../components/chat/FanChatPanel';
import AskMatchPanel from '../components/ai/AskMatchPanel';
import { LoadingSkeleton } from '../components/common/CommonUi';

const TABS = [
  { key: 'overview', label: 'Overview' },
  { key: 'commentary', label: 'Commentary' },
  { key: 'scorecard', label: 'Scorecard' },
  { key: 'predictions', label: 'Predictions' },
  { key: 'leaderboard', label: 'Leaderboard' },
];

export default function MatchCentrePage() {
  const { matchId = 'demo' } = useParams();
  const { isAuthenticated } = useAuth();
  const [activeTab, setActiveTab] = useState('overview');

  const {
    detail,
    balls,
    chatMessages,
    setChatMessages,
    leaderboard,
    predictionCtx,
    wsStatus,
    replayedCount,
    loading,
    error,
    refreshPredictionContext,
  } = useMatchLive(matchId, isAuthenticated);

  if (loading) {
    return (
      <div className="container py-4">
        <LoadingSkeleton rows={4} height={110} />
      </div>
    );
  }

  if (error || !detail) {
    return (
      <div className="container py-5">
        <div className="kb-card p-5 text-center">
          <h4 className="fw-bold mb-2">Match Not Available</h4>
          <p className="text-muted mb-4">{error || 'Unable to find the requested match.'}</p>
          <Link to="/" className="btn btn-kb-navy px-4">
            Back to Matches
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="container py-3 py-md-4">
      <div className="mb-2">
        <Link to="/" className="small text-muted text-decoration-none d-inline-flex align-items-center gap-1">
          <ArrowLeft size={14} />
          All Matches
        </Link>
      </div>

      {/* Persistent live scoreboard */}
      <LiveScoreboardHeader
        detail={detail}
        balls={balls}
        wsStatus={wsStatus}
        replayedCount={replayedCount}
      />

      <div className="row g-3">
        {/* Main tabbed column */}
        <div className="col-lg-8">
          <div className="kb-card p-2 mb-3">
            <div className="kb-tabs" role="tablist" aria-label="Match centre sections">
              {TABS.map((t) => (
                <button
                  key={t.key}
                  type="button"
                  role="tab"
                  aria-selected={activeTab === t.key}
                  onClick={() => setActiveTab(t.key)}
                  className={`kb-tab-btn ${activeTab === t.key ? 'active' : ''}`}
                >
                  {t.label}
                </button>
              ))}
            </div>
          </div>

          {activeTab === 'overview' && (
            <MatchOverviewTab detail={detail} balls={balls} />
          )}
          {activeTab === 'commentary' && (
            <CommentaryFeed balls={balls} />
          )}
          {activeTab === 'scorecard' && (
            <ScorecardView scorecards={detail.inningsScorecards || []} />
          )}
          {activeTab === 'predictions' && (
            <PredictionPanel
              matchId={matchId}
              predictionCtx={predictionCtx}
              onSubmitted={refreshPredictionContext}
            />
          )}
          {activeTab === 'leaderboard' && (
            <LeaderboardView data={leaderboard} />
          )}
        </div>

        {/* Right sidebar: Ask the Match AI + Live Fan Chat */}
        <div className="col-lg-4 d-flex flex-column gap-3">
          <AskMatchPanel matchId={matchId} />
          <FanChatPanel
            matchId={matchId}
            messages={chatMessages}
            setMessages={setChatMessages}
          />
        </div>
      </div>
    </div>
  );
}
