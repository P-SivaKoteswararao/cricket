import { Crown, Medal, Trophy } from 'lucide-react';
import { EmptyState } from '../common/CommonUi';

export default function LeaderboardView({ data, compact = false }) {
  if (!data || !data.entries?.length) {
    return (
      <div className="kb-card p-3">
        <EmptyState
          icon={Trophy}
          title="Leaderboard is warming up"
          description="Submit over predictions to earn points and claim the top spot."
        />
      </div>
    );
  }

  const podium = data.podium || [];
  const first = podium[0];
  const second = podium[1];
  const third = podium[2];
  const currentUser = data.currentUserRank;

  const renderPodiumCard = (entry, place) => {
    if (!entry) return null;
    const isFirst = place === 1;
    const iconColor = place === 1 ? '#B6F23A' : place === 2 ? '#64748b' : '#ea580c';
    return (
      <div className={`podium-card podium-${place} h-100`}>
        <div className="mb-2">
          {isFirst ? (
            <Crown size={26} style={{ color: iconColor }} />
          ) : (
            <Medal size={22} style={{ color: iconColor }} />
          )}
        </div>
        <div className={`badge rounded-pill mb-2 ${isFirst ? '' : 'bg-light text-dark border'}`} style={isFirst ? { backgroundColor: '#B6F23A', color: '#101B35' } : undefined}>
          #{place}
        </div>
        <div className="fw-bold text-truncate">{entry.displayName}</div>
        <div className={`small mb-2 text-truncate ${isFirst ? 'text-white-50' : 'text-muted'}`}>
          @{entry.username}
        </div>
        <div className="fs-4 fw-extrabold tabular-nums" style={{ fontWeight: 800, color: isFirst ? '#B6F23A' : '#00A86B' }}>
          {entry.totalPoints}
          <span className={`fs-6 fw-normal ms-1 ${isFirst ? 'text-white-50' : 'text-muted'}`}>pts</span>
        </div>
        <div className={`small mt-1 tabular-nums ${isFirst ? 'text-white-50' : 'text-muted'}`}>
          {entry.correctPredictions} exact · {entry.accuracyPercent}%
        </div>
      </div>
    );
  };

  return (
    <div className="d-flex flex-column gap-3">
      {/* Podium */}
      {!compact && podium.length > 0 && (
        <div className="row g-3 align-items-end">
          <div className="col-md-4 order-2 order-md-1">
            {renderPodiumCard(second, 2)}
          </div>
          <div className="col-md-4 order-1 order-md-2">
            <div className="mb-md-3">{renderPodiumCard(first, 1)}</div>
          </div>
          <div className="col-md-4 order-3">
            {renderPodiumCard(third, 3)}
          </div>
        </div>
      )}

      {/* Current user highlight */}
      {currentUser && (
        <div className="kb-card p-3 d-flex flex-wrap align-items-center justify-content-between gap-2 border-start border-4" style={{ borderLeftColor: '#00A86B' }}>
          <div>
            <span className="small text-muted d-block">Your Current Position</span>
            <span className="fw-bold">
              Rank #{currentUser.rank} · {currentUser.displayName} (@{currentUser.username})
            </span>
          </div>
          <div className="text-end tabular-nums">
            <span className="fs-5 fw-bold" style={{ color: '#00A86B' }}>
              {currentUser.totalPoints} pts
            </span>
            <div className="small text-muted">
              {currentUser.correctPredictions}/{currentUser.totalPredictions} exact picks
            </div>
          </div>
        </div>
      )}

      {/* Full Rankings Table */}
      <div className="kb-card overflow-hidden">
        <div className="p-3 border-bottom d-flex align-items-center justify-content-between">
          <h6 className="fw-bold mb-0 d-flex align-items-center gap-2">
            <Trophy size={16} style={{ color: '#00A86B' }} />
            Fan Rankings
          </h6>
          <span className="small text-muted tabular-nums">{data.totalFans} fans</span>
        </div>
        <div className="table-responsive">
          <table className="table table-hover align-middle mb-0 small">
            <thead className="table-light">
              <tr>
                <th className="ps-3" style={{ width: 64 }}>Rank</th>
                <th>Fan</th>
                <th className="text-end">Exact Picks</th>
                <th className="text-end d-none d-sm-table-cell">Accuracy</th>
                <th className="text-end pe-3">Points</th>
              </tr>
            </thead>
            <tbody className="tabular-nums">
              {data.entries.map((entry) => (
                <tr
                  key={entry.userId}
                  style={entry.isCurrentUser ? { backgroundColor: 'rgba(0, 168, 107, 0.08)' } : undefined}
                >
                  <td className="ps-3 fw-bold">
                    {entry.rank <= 3 ? (
                      <span className="badge rounded-pill" style={{ backgroundColor: '#101B35', color: '#B6F23A' }}>
                        #{entry.rank}
                      </span>
                    ) : (
                      `#${entry.rank}`
                    )}
                  </td>
                  <td>
                    <div className="fw-semibold">
                      {entry.displayName}{' '}
                      {entry.isCurrentUser && (
                        <span className="badge bg-success-subtle text-success ms-1">You</span>
                      )}
                    </div>
                    <div className="text-muted" style={{ fontSize: '0.75rem' }}>
                      @{entry.username}
                    </div>
                  </td>
                  <td className="text-end">{entry.correctPredictions}</td>
                  <td className="text-end d-none d-sm-table-cell text-muted">
                    {entry.accuracyPercent}%
                  </td>
                  <td className="text-end pe-3 fw-bold" style={{ color: '#101B35' }}>
                    {entry.totalPoints}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
