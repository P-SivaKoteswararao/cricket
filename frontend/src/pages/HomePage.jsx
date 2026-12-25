import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Trophy, CalendarClock, Radio, CheckCircle2, ArrowRight } from 'lucide-react';
import { matchApi } from '../api/matchApi';
import { leaderboardApi } from '../api/leaderboardApi';
import { DEMO_MATCH_ID } from '../constants/config';
import FeaturedMatchBanner from '../components/matches/FeaturedMatchBanner';
import MatchCard from '../components/matches/MatchCard';
import { EmptyState, LoadingSkeleton } from '../components/common/CommonUi';
import { extractApiError } from '../utils/formatters';

export default function HomePage() {
  const [matches, setMatches] = useState([]);
  const [topFans, setTopFans] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let active = true;
    async function load() {
      setLoading(true);
      setError(null);
      try {
        const [matchList, lb] = await Promise.all([
          matchApi.list(),
          leaderboardApi.get(5).catch(() => ({ entries: [] })),
        ]);
        if (!active) return;
        setMatches(matchList || []);
        setTopFans(lb?.entries?.slice(0, 3) || []);
      } catch (err) {
        if (active) setError(extractApiError(err, 'Could not load matches.'));
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => {
      active = false;
    };
  }, []);

  const featuredMatch = matches.find((m) => m.id === DEMO_MATCH_ID) || matches.find((m) => m.featured) || matches[0];
  const liveMatches = matches.filter((m) => m.status === 'LIVE' || m.status === 'INNINGS_BREAK');
  const recentMatches = matches.filter((m) => m.status === 'COMPLETED');
  const upcomingMatches = matches.filter((m) => m.status === 'UPCOMING');

  return (
    <div className="container py-4">
      {loading ? (
        <LoadingSkeleton rows={3} height={150} />
      ) : error ? (
        <div className="alert alert-danger">{error}</div>
      ) : (
        <>
          <FeaturedMatchBanner match={featuredMatch} />

          {/* Live Matches */}
          <section className="mb-4">
            <div className="d-flex align-items-center justify-content-between mb-3">
              <h2 className="h5 fw-bold mb-0 d-flex align-items-center gap-2">
                <Radio size={19} className="text-danger" />
                Live Matches
              </h2>
              <Link to={`/matches/${DEMO_MATCH_ID}`} className="small fw-semibold text-decoration-none" style={{ color: '#00A86B' }}>
                Demo Match <ArrowRight size={14} />
              </Link>
            </div>
            {liveMatches.length > 0 ? (
              <div className="row g-3">
                {liveMatches.map((m) => (
                  <div className="col-md-6 col-lg-4" key={m.id}>
                    <MatchCard match={m} />
                  </div>
                ))}
              </div>
            ) : (
              <div className="kb-card p-3">
                <EmptyState icon={Radio} title="No live matches right now" description="Check upcoming fixtures or start the demo match from Admin." />
              </div>
            )}
          </section>

          {/* Leaderboard Snapshot Strip */}
          {topFans.length > 0 && (
            <section className="mb-4">
              <div className="kb-card p-3 p-md-4 d-flex flex-column flex-lg-row align-items-lg-center justify-content-between gap-3">
                <div>
                  <h2 className="h6 fw-bold mb-1 d-flex align-items-center gap-2">
                    <Trophy size={18} style={{ color: '#00A86B' }} />
                    Top Predictors Leaderboard
                  </h2>
                  <p className="text-muted small mb-0">
                    Predict upcoming over scores (0–5, 6–10, 11+) and climb the live rankings.
                  </p>
                </div>
                <div className="d-flex flex-wrap gap-2">
                  {topFans.map((fan) => (
                    <div key={fan.userId} className="px-3 py-2 rounded-3 bg-light border d-flex align-items-center gap-2 small tabular-nums">
                      <span className="badge rounded-pill" style={{ backgroundColor: '#101B35', color: '#B6F23A' }}>
                        #{fan.rank}
                      </span>
                      <span className="fw-semibold">{fan.displayName}</span>
                      <span className="text-success fw-bold">{fan.totalPoints} pts</span>
                    </div>
                  ))}
                  <Link to="/leaderboard" className="btn btn-kb-navy btn-sm px-3 d-inline-flex align-items-center gap-1">
                    Full Board <ArrowRight size={14} />
                  </Link>
                </div>
              </div>
            </section>
          )}

          {/* Recent Matches */}
          <section className="mb-4">
            <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
              <CheckCircle2 size={19} style={{ color: '#00A86B' }} />
              Recent Results
            </h2>
            {recentMatches.length > 0 ? (
              <div className="row g-3">
                {recentMatches.map((m) => (
                  <div className="col-md-6" key={m.id}>
                    <MatchCard match={m} />
                  </div>
                ))}
              </div>
            ) : (
              <div className="kb-card p-3">
                <EmptyState icon={CheckCircle2} title="No recent matches" />
              </div>
            )}
          </section>

          {/* Upcoming Matches */}
          <section>
            <h2 className="h5 fw-bold mb-3 d-flex align-items-center gap-2">
              <CalendarClock size={19} style={{ color: '#101B35' }} />
              Upcoming Fixtures
            </h2>
            {upcomingMatches.length > 0 ? (
              <div className="row g-3">
                {upcomingMatches.map((m) => (
                  <div className="col-md-6" key={m.id}>
                    <MatchCard match={m} />
                  </div>
                ))}
              </div>
            ) : (
              <div className="kb-card p-3">
                <EmptyState icon={CalendarClock} title="No upcoming fixtures" />
              </div>
            )}
          </section>
        </>
      )}
    </div>
  );
}
