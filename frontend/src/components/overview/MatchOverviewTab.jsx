import { Activity, Award, Zap } from 'lucide-react';
import { getBallBadgeClass } from '../../utils/cricket';

export default function MatchOverviewTab({ detail, balls = [] }) {
  const m = detail?.match;
  if (!m) return null;

  const activeBatters = [detail.striker, detail.nonStriker].filter(Boolean);
  const bowler = detail.currentBowler;
  const overSummaries = detail.overSummaries || [];
  const latestBall = balls[0];

  return (
    <div className="d-flex flex-column gap-3">
      {/* Live ball highlight */}
      {latestBall && (
        <div className="kb-card p-3 border-start border-4" style={{ borderLeftColor: latestBall.wicket ? '#dc2626' : '#00A86B' }}>
          <div className="d-flex align-items-start gap-3">
            <span className={getBallBadgeClass(latestBall.badge)} style={{ minWidth: 40, height: 40, fontSize: '0.9rem' }}>
              {latestBall.badge}
            </span>
            <div className="flex-grow-1">
              <div className="d-flex align-items-center justify-content-between gap-2 mb-1">
                <span className="fw-bold small text-uppercase" style={{ color: '#00A86B' }}>
                  Latest Delivery · Over {latestBall.overBallLabel}
                </span>
                <span className="badge bg-light text-muted tabular-nums">seq #{latestBall.seq}</span>
              </div>
              <p className="mb-1 fw-medium">{latestBall.commentaryText}</p>
              {latestBall.aiCommentary && (
                <p className="mb-0 small text-muted fst-italic">
                  AI Take: {latestBall.aiCommentary}
                </p>
              )}
            </div>
          </div>
        </div>
      )}

      {/* Crease batters & bowler */}
      <div className="row g-3">
        <div className="col-md-7">
          <div className="kb-card p-3 h-100">
            <h6 className="fw-bold mb-3 d-flex align-items-center gap-2">
              <Zap size={16} style={{ color: '#00A86B' }} />
              At the Crease
            </h6>
            {activeBatters.length > 0 ? (
              <div className="table-responsive">
                <table className="table table-sm align-middle mb-0">
                  <thead className="text-muted small">
                    <tr>
                      <th>Batter</th>
                      <th className="text-end">R</th>
                      <th className="text-end">B</th>
                      <th className="text-end">4s</th>
                      <th className="text-end">6s</th>
                      <th className="text-end">SR</th>
                    </tr>
                  </thead>
                  <tbody className="tabular-nums">
                    {activeBatters.map((b, idx) => (
                      <tr key={b.playerName}>
                        <td className="fw-semibold">
                          {b.playerName}
                          {idx === 0 && <span className="text-success ms-1">*</span>}
                        </td>
                        <td className="text-end fw-bold">{b.runs}</td>
                        <td className="text-end text-muted">{b.balls}</td>
                        <td className="text-end text-muted">{b.fours}</td>
                        <td className="text-end text-muted">{b.sixes}</td>
                        <td className="text-end">{Number(b.strikeRate).toFixed(1)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <p className="text-muted small mb-0">Match has not started yet.</p>
            )}
          </div>
        </div>

        <div className="col-md-5">
          <div className="kb-card p-3 h-100">
            <h6 className="fw-bold mb-3 d-flex align-items-center gap-2">
              <Activity size={16} style={{ color: '#101B35' }} />
              Current Bowler
            </h6>
            {bowler ? (
              <div>
                <div className="fw-bold fs-6 mb-2">{bowler.bowlerName}</div>
                <div className="row g-2 text-center tabular-nums">
                  <div className="col-3">
                    <div className="bg-light rounded-3 py-2">
                      <div className="text-muted" style={{ fontSize: '0.7rem' }}>O</div>
                      <div className="fw-bold">{bowler.overs}</div>
                    </div>
                  </div>
                  <div className="col-3">
                    <div className="bg-light rounded-3 py-2">
                      <div className="text-muted" style={{ fontSize: '0.7rem' }}>R</div>
                      <div className="fw-bold">{bowler.runsConceded}</div>
                    </div>
                  </div>
                  <div className="col-3">
                    <div className="bg-light rounded-3 py-2">
                      <div className="text-muted" style={{ fontSize: '0.7rem' }}>W</div>
                      <div className="fw-bold text-danger">{bowler.wickets}</div>
                    </div>
                  </div>
                  <div className="col-3">
                    <div className="bg-light rounded-3 py-2">
                      <div className="text-muted" style={{ fontSize: '0.7rem' }}>ECON</div>
                      <div className="fw-bold">{Number(bowler.economy).toFixed(1)}</div>
                    </div>
                  </div>
                </div>
              </div>
            ) : (
              <p className="text-muted small mb-0">No active bowler recorded yet.</p>
            )}
          </div>
        </div>
      </div>

      {/* Over summaries */}
      <div className="kb-card p-3">
        <div className="d-flex align-items-center justify-content-between mb-3">
          <h6 className="fw-bold mb-0 d-flex align-items-center gap-2">
            <Award size={16} style={{ color: '#00A86B' }} />
            Over Summaries
          </h6>
          <span className="small text-muted">{m.tossSummary}</span>
        </div>

        {overSummaries.length > 0 ? (
          <div className="d-flex flex-column gap-2">
            {overSummaries.slice(0, 6).map((ov) => (
              <div
                key={`${ov.inningsNumber}-${ov.overNumber}`}
                className="d-flex flex-wrap align-items-center justify-content-between gap-2 p-2 px-3 rounded-3 bg-light"
              >
                <div className="d-flex align-items-center gap-3">
                  <span className="badge rounded-pill px-2 py-1" style={{ backgroundColor: '#101B35', color: '#B6F23A' }}>
                    OV {ov.displayOver}
                  </span>
                  <span className="small fw-semibold">{ov.bowlerName}</span>
                </div>
                <div className="d-flex align-items-center gap-1 flex-wrap">
                  {ov.balls.map((badge, idx) => (
                    <span key={idx} className={getBallBadgeClass(badge)} style={{ minWidth: 28, height: 28, fontSize: '0.7rem' }}>
                      {badge}
                    </span>
                  ))}
                </div>
                <div className="text-end small tabular-nums fw-bold">
                  {ov.runs} runs · {ov.wickets} wkt
                  <span className="text-muted fw-normal ms-2">
                    ({ov.scoreAtEnd}/{ov.wicketsAtEnd})
                  </span>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <p className="text-muted small mb-0">Over summaries will appear as soon as deliveries are bowled.</p>
        )}
      </div>
    </div>
  );
}
