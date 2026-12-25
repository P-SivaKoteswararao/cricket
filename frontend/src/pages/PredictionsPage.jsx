import { Link } from 'react-router-dom';
import { Radio, Target } from 'lucide-react';
import { DEMO_MATCH_ID } from '../constants/config';
import { useAuth } from '../context/AuthContext';
import { useMatchLive } from '../hooks/useMatchLive';
import PredictionPanel from '../components/predictions/PredictionPanel';
import { ConnectionIndicator, LoadingSkeleton } from '../components/common/CommonUi';

export default function PredictionsPage() {
  const { isAuthenticated } = useAuth();
  const {
    detail,
    predictionCtx,
    wsStatus,
    replayedCount,
    loading,
    refreshPredictionContext,
  } = useMatchLive(DEMO_MATCH_ID, isAuthenticated);

  return (
    <div className="container py-4">
      <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
        <div>
          <h1 className="h4 fw-bold mb-1 d-flex align-items-center gap-2">
            <Target size={22} style={{ color: '#00A86B' }} />
            Over Score Predictions
          </h1>
          <p className="text-muted small mb-0">
            Live match: <strong>{detail?.match?.title || 'India XI vs Australia XI'}</strong>
            {detail?.match && (
              <span className="ms-2 tabular-nums">
                ({detail.match.currentInnings === 1 ? detail.match.innings1Runs : detail.match.innings2Runs}/
                {detail.match.currentInnings === 1 ? detail.match.innings1Wickets : detail.match.innings2Wickets} ·{' '}
                {detail.match.currentInnings === 1 ? detail.match.innings1Overs : detail.match.innings2Overs} ov)
              </span>
            )}
          </p>
        </div>
        <div className="d-flex align-items-center gap-2">
          <ConnectionIndicator status={wsStatus} replayedCount={replayedCount} />
          <Link to={`/matches/${DEMO_MATCH_ID}`} className="btn btn-kb-navy btn-sm d-inline-flex align-items-center gap-1">
            <Radio size={14} />
            Live Centre
          </Link>
        </div>
      </div>

      {loading ? (
        <LoadingSkeleton rows={2} height={180} />
      ) : (
        <PredictionPanel
          matchId={DEMO_MATCH_ID}
          predictionCtx={predictionCtx}
          onSubmitted={refreshPredictionContext}
        />
      )}
    </div>
  );
}
