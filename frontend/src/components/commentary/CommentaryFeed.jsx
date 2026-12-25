import { MessageSquareText, Sparkles } from 'lucide-react';
import { getBallBadgeClass } from '../../utils/cricket';
import { formatTimeWithSeconds } from '../../utils/formatters';
import { EmptyState } from '../common/CommonUi';

export default function CommentaryFeed({ balls = [] }) {
  if (!balls.length) {
    return (
      <div className="kb-card p-3">
        <EmptyState
          icon={MessageSquareText}
          title="No ball-by-ball commentary yet"
          description="Commentary streams live automatically when play begins."
        />
      </div>
    );
  }

  return (
    <div className="kb-card p-3">
      <div className="d-flex align-items-center justify-content-between mb-3">
        <h6 className="fw-bold mb-0">Ball-by-Ball Commentary</h6>
        <span className="small text-muted">{balls.length} recent deliveries</span>
      </div>

      <div className="d-flex flex-column gap-3">
        {balls.map((b) => (
          <div key={b.seq} className="pb-3 border-bottom last-border-0">
            <div className="d-flex align-items-start gap-3">
              <div className="text-center flex-shrink-0" style={{ width: 46 }}>
                <div className="small fw-bold text-muted tabular-nums mb-1">{b.overBallLabel}</div>
                <span className={getBallBadgeClass(b.badge)}>{b.badge}</span>
              </div>

              <div className="flex-grow-1">
                <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-1">
                  <span className="small fw-semibold" style={{ color: '#101B35' }}>
                    {b.bowlerName} to {b.batterName}
                  </span>
                  <span className="small text-muted tabular-nums">
                    {b.teamScore}/{b.teamWickets} · {formatTimeWithSeconds(b.eventTimestamp)}
                  </span>
                </div>
                <p className="mb-1 small">{b.commentaryText}</p>
                {b.aiCommentary && (
                  <div className="d-inline-flex align-items-start gap-1 small px-2 py-1 rounded-2 mt-1" style={{ backgroundColor: 'rgba(0, 168, 107, 0.08)', color: '#065f46' }}>
                    <Sparkles size={13} className="mt-1 flex-shrink-0" />
                    <span>{b.aiCommentary}</span>
                  </div>
                )}
              </div>
            </div>

            {b.overCompleted && (
              <div className="mt-2 px-3 py-1 rounded-3 small fw-semibold d-flex justify-content-between" style={{ backgroundColor: '#101B35', color: '#B6F23A' }}>
                <span>End of Over {b.displayOver}</span>
                <span className="tabular-nums">
                  {b.teamScore}/{b.teamWickets} (CRR {Number(b.runRate).toFixed(2)})
                </span>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
