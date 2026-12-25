import { MapPin } from 'lucide-react';
import { ConnectionIndicator, StatusBadge, TeamCrest } from '../common/CommonUi';
import { getBallBadgeClass } from '../../utils/cricket';

export default function LiveScoreboardHeader({ detail, balls = [], wsStatus, replayedCount }) {
  const m = detail?.match;
  if (!m) return null;

  const isInn1 = m.currentInnings === 1;
  const activeRuns = isInn1 ? m.innings1Runs : m.innings2Runs;
  const activeWickets = isInn1 ? m.innings1Wickets : m.innings2Wickets;
  const activeOvers = isInn1 ? m.innings1Overs : m.innings2Overs;
  const activeTeamName = isInn1 ? m.teamAName : m.teamBName;
  const activeShort = isInn1 ? m.teamAShortName : m.teamBShortName;
  const activeColor = isInn1 ? m.teamAColor : m.teamBColor;

  const recentChips = [...balls].slice(0, 12).reverse();

  return (
    <section className="kb-scoreboard-header p-3 p-md-4 mb-3">
      <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
        <div className="d-flex flex-wrap align-items-center gap-2">
          <StatusBadge status={m.status} />
          <ConnectionIndicator status={wsStatus} replayedCount={replayedCount} />
          <span className="small text-white-50 d-none d-sm-inline">
            {m.seriesName}
          </span>
        </div>
        <div className="small text-white-50 d-flex align-items-center gap-1">
          <MapPin size={13} />
          <span>{m.venue}</span>
        </div>
      </div>

      <div className="row align-items-center g-3">
        <div className="col-lg-6">
          <div className="d-flex align-items-center gap-3">
            <TeamCrest shortName={activeShort} color={activeColor} size={54} />
            <div>
              <div className="text-white-50 small fw-semibold">
                {activeTeamName} · Innings {m.currentInnings} ({m.format})
              </div>
              <div className="d-flex align-items-baseline gap-2 flex-wrap">
                <span className="kb-score-big tabular-nums">
                  {activeRuns}/{activeWickets}
                </span>
                <span className="fs-5 text-white-50 fw-semibold tabular-nums">
                  ({activeOvers} / {m.oversPerInnings} ov)
                </span>
              </div>
              {!isInn1 && (
                <div className="small text-white-50 tabular-nums mt-1">
                  {m.teamAShortName}: {m.innings1Runs}/{m.innings1Wickets} ({m.innings1Overs}) · Target {m.target}
                </div>
              )}
            </div>
          </div>
          <div className="mt-2 small fw-medium" style={{ color: '#B6F23A' }}>
            {m.statusText}
          </div>
        </div>

        <div className="col-lg-6">
          <div className="d-flex flex-wrap gap-2 justify-content-lg-end mb-3">
            <div className="kb-stat-pill text-center">
              <div className="text-white-50" style={{ fontSize: '0.7rem' }}>CRR</div>
              <div className="fw-bold tabular-nums">{Number(m.currentRunRate || 0).toFixed(2)}</div>
            </div>
            {m.requiredRunRate !== null && m.requiredRunRate !== undefined && (
              <div className="kb-stat-pill text-center">
                <div className="text-white-50" style={{ fontSize: '0.7rem' }}>RRR</div>
                <div className="fw-bold tabular-nums" style={{ color: '#B6F23A' }}>
                  {Number(m.requiredRunRate).toFixed(2)}
                </div>
              </div>
            )}
            <div className="kb-stat-pill text-center">
              <div className="text-white-50" style={{ fontSize: '0.7rem' }}>P&apos;SHIP</div>
              <div className="fw-bold tabular-nums">
                {detail.partnershipRuns} ({detail.partnershipBalls})
              </div>
            </div>
            <div className="kb-stat-pill text-center">
              <div className="text-white-50" style={{ fontSize: '0.7rem' }}>4s / 6s</div>
              <div className="fw-bold tabular-nums">
                {detail.totalFours} / {detail.totalSixes}
              </div>
            </div>
            <div className="kb-stat-pill text-center">
              <div className="text-white-50" style={{ fontSize: '0.7rem' }}>SEQ</div>
              <div className="fw-bold tabular-nums">#{m.lastSeq}</div>
            </div>
          </div>

          <div className="d-flex align-items-center justify-content-lg-end gap-2 flex-wrap">
            <span className="text-white-50 small me-1">Recent:</span>
            <div className="d-flex align-items-center gap-1 flex-wrap">
              {recentChips.length > 0 ? (
                recentChips.map((b) => (
                  <span
                    key={b.seq}
                    className={getBallBadgeClass(b.badge)}
                    title={`Over ${b.overBallLabel}: ${b.commentaryText}`}
                  >
                    {b.badge}
                  </span>
                ))
              ) : (
                <span className="text-white-50 small">Waiting for first ball…</span>
              )}
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
