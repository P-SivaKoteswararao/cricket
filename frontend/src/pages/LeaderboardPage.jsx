import { useCallback, useEffect, useState } from 'react';
import { RefreshCw, Trophy } from 'lucide-react';
import { leaderboardApi } from '../api/leaderboardApi';
import LeaderboardView from '../components/leaderboard/LeaderboardView';
import { LoadingSkeleton } from '../components/common/CommonUi';
import { extractApiError } from '../utils/formatters';

export default function LeaderboardPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await leaderboardApi.get(50);
      setData(res);
    } catch (err) {
      setError(extractApiError(err, 'Unable to fetch leaderboard.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
    const timer = window.setInterval(load, 15000);
    return () => window.clearInterval(timer);
  }, [load]);

  return (
    <div className="container py-4">
      <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-4">
        <div>
          <h1 className="h4 fw-bold mb-1 d-flex align-items-center gap-2">
            <Trophy size={22} style={{ color: '#00A86B' }} />
            Fan Leaderboard
          </h1>
          <p className="text-muted small mb-0">
            Live rankings updated automatically whenever over predictions are settled.
          </p>
        </div>
        <button
          type="button"
          onClick={load}
          className="btn btn-outline-secondary btn-sm d-inline-flex align-items-center gap-1"
          disabled={loading}
        >
          <RefreshCw size={14} />
          Refresh
        </button>
      </div>

      {loading && !data ? (
        <LoadingSkeleton rows={3} height={100} />
      ) : error ? (
        <div className="alert alert-danger">{error}</div>
      ) : (
        <LeaderboardView data={data} />
      )}
    </div>
  );
}
