import { Link } from 'react-router-dom';
import { ChevronRight, MapPin } from 'lucide-react';
import { StatusBadge, TeamCrest } from '../common/CommonUi';
import { formatSchedule } from '../../utils/formatters';

export default function MatchCard({ match }) {
  const hasInn1 = match.innings1Runs > 0 || match.innings1Wickets > 0 || match.innings1Overs !== '0.0';
  const hasInn2 = match.innings2Runs > 0 || match.innings2Wickets > 0 || match.innings2Overs !== '0.0';

  return (
    <Link to={`/matches/${match.id}`} className="text-decoration-none text-reset d-block h-100">
      <article className="kb-card kb-card-hover p-3 h-100 d-flex flex-column justify-content-between">
        <div>
          <div className="d-flex align-items-center justify-content-between gap-2 mb-2">
            <span className="text-muted small fw-medium text-truncate">{match.seriesName}</span>
            <StatusBadge status={match.status} />
          </div>

          <div className="d-flex flex-column gap-2 my-3">
            <div className="d-flex align-items-center justify-content-between">
              <div className="d-flex align-items-center gap-2 min-width-0">
                <TeamCrest shortName={match.teamAShortName} color={match.teamAColor} size={34} />
                <span className="fw-bold text-truncate">{match.teamAName}</span>
              </div>
              <div className="text-end tabular-nums">
                {hasInn1 ? (
                  <>
                    <span className="fw-bold fs-6">
                      {match.innings1Runs}/{match.innings1Wickets}
                    </span>
                    <span className="text-muted small ms-1">({match.innings1Overs})</span>
                  </>
                ) : (
                  <span className="text-muted small">—</span>
                )}
              </div>
            </div>

            <div className="d-flex align-items-center justify-content-between">
              <div className="d-flex align-items-center gap-2 min-width-0">
                <TeamCrest shortName={match.teamBShortName} color={match.teamBColor} size={34} />
                <span className="fw-bold text-truncate">{match.teamBName}</span>
              </div>
              <div className="text-end tabular-nums">
                {hasInn2 ? (
                  <>
                    <span className="fw-bold fs-6">
                      {match.innings2Runs}/{match.innings2Wickets}
                    </span>
                    <span className="text-muted small ms-1">({match.innings2Overs})</span>
                  </>
                ) : (
                  <span className="text-muted small">
                    {match.status === 'UPCOMING' ? 'TBD' : 'Yet to bat'}
                  </span>
                )}
              </div>
            </div>
          </div>
        </div>

        <div className="pt-2 border-top d-flex align-items-center justify-content-between gap-2">
          <div className="small text-truncate">
            <span className={match.status === 'LIVE' ? 'text-success fw-semibold' : 'text-muted'}>
              {match.status === 'UPCOMING' ? formatSchedule(match.scheduledAt) : match.statusText}
            </span>
            <div className="text-muted d-flex align-items-center gap-1" style={{ fontSize: '0.74rem' }}>
              <MapPin size={12} />
              <span className="text-truncate">{match.venue}</span>
            </div>
          </div>
          <span className="text-navy fw-semibold small d-inline-flex align-items-center flex-shrink-0" style={{ color: '#00A86B' }}>
            {match.status === 'LIVE' ? 'Watch' : 'Center'}
            <ChevronRight size={15} />
          </span>
        </div>
      </article>
    </Link>
  );
}
