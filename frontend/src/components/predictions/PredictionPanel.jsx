import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, Lock, Target, Trophy } from 'lucide-react';
import { PREDICTION_OPTIONS, PREDICTION_SCORING_RULES } from '../../constants/predictions';
import { predictionApi } from '../../api/predictionApi';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { extractApiError } from '../../utils/formatters';

export default function PredictionPanel({ matchId, predictionCtx, onSubmitted }) {
  const { isAuthenticated } = useAuth();
  const { addToast } = useToast();
  const [selected, setSelected] = useState(predictionCtx?.existingPrediction?.predictedBucket || '');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    setSelected(predictionCtx?.existingPrediction?.predictedBucket || '');
    setError(null);
  }, [predictionCtx?.targetOver, predictionCtx?.existingPrediction?.predictedBucket]);

  const open = Boolean(predictionCtx?.openForPredictions);
  const existing = predictionCtx?.existingPrediction;
  const isLocked = existing && existing.status !== 'PENDING';
  const history = predictionCtx?.history || [];

  const handleSubmit = async () => {
    if (!selected) return;
    setSubmitting(true);
    setError(null);
    try {
      await predictionApi.submit(matchId, {
        bucket: selected,
        targetOver: predictionCtx?.targetOver,
      });
      addToast(
        `Prediction locked in for Over ${predictionCtx?.displayTargetOver}!`,
        'success'
      );
      onSubmitted?.();
    } catch (err) {
      const msg = extractApiError(err, 'Could not submit prediction.');
      setError(msg);
      addToast(msg, 'error');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="d-flex flex-column gap-3">
      <div className="kb-card p-3 p-md-4">
        <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
          <div>
            <h5 className="fw-bold mb-1 d-flex align-items-center gap-2">
              <Target size={19} style={{ color: '#00A86B' }} />
              Predict Over {predictionCtx?.displayTargetOver ?? '—'}
            </h5>
            <p className="text-muted small mb-0">
              How many runs will be scored in the upcoming over (Innings {predictionCtx?.inningsNumber ?? 1})?
            </p>
          </div>
          {open && !isLocked ? (
            <span className="badge rounded-pill bg-success-subtle text-success px-3 py-2">
              Open · {predictionCtx?.ballsRemainingInCurrentOver ?? 6} balls left to lock
            </span>
          ) : (
            <span className="badge rounded-pill bg-secondary-subtle text-secondary px-3 py-2 d-inline-flex align-items-center gap-1">
              <Lock size={13} />
              Locked
            </span>
          )}
        </div>

        {/* Scoring rules pill bar */}
        <div className="d-flex flex-wrap gap-2 mb-3">
          {PREDICTION_SCORING_RULES.map((rule) => (
            <span
              key={rule.label}
              className={`badge rounded-pill bg-${rule.variant}-subtle text-${rule.variant === 'warning' ? 'warning-emphasis' : rule.variant} px-2 py-1`}
              style={{ fontSize: '0.73rem' }}
            >
              {rule.label}: {rule.points} pts
            </span>
          ))}
        </div>

        {!isAuthenticated ? (
          <div className="bg-light rounded-3 p-4 text-center">
            <Trophy size={30} className="mb-2" style={{ color: '#00A86B' }} />
            <h6 className="fw-bold mb-1">Join the Prediction League</h6>
            <p className="text-muted small mb-3">
              Sign in or create a free fan account to predict upcoming overs and climb the leaderboard.
            </p>
            <div className="d-flex justify-content-center gap-2">
              <Link to="/login" className="btn btn-kb-navy btn-sm px-4">Login</Link>
              <Link to="/signup" className="btn btn-kb-green btn-sm px-4">Sign Up</Link>
            </div>
          </div>
        ) : (
          <>
            {!open && (
              <div className="alert alert-secondary py-2 small mb-3 d-flex align-items-center gap-2">
                <Lock size={15} />
                <span>{predictionCtx?.lockReason || 'Predictions are currently locked for this over.'}</span>
              </div>
            )}

            {error && (
              <div className="alert alert-danger py-2 small mb-3">{error}</div>
            )}

            <div className="row g-2 mb-3">
              {PREDICTION_OPTIONS.map((opt) => {
                const isSelected = selected === opt.key;
                return (
                  <div className="col-sm-4" key={opt.key}>
                    <button
                      type="button"
                      className={`pred-option h-100 ${isSelected ? 'selected' : ''}`}
                      disabled={!open || isLocked || submitting}
                      onClick={() => setSelected(opt.key)}
                    >
                      <div className="d-flex align-items-center justify-content-between mb-1">
                        <span className="fw-bold fs-6">{opt.label}</span>
                        {isSelected && <CheckCircle2 size={18} style={{ color: '#00A86B' }} />}
                      </div>
                      <div className="small text-muted">{opt.description}</div>
                    </button>
                  </div>
                );
              })}
            </div>

            <div className="d-flex flex-wrap align-items-center justify-content-between gap-2">
              <div className="small text-muted">
                {existing ? (
                  <>
                    Current pick: <strong>{existing.predictedLabel}</strong> · Status:{' '}
                    <span className="badge bg-light text-dark border">{existing.status}</span>
                  </>
                ) : (
                  'Select a range before the first ball of the over is bowled.'
                )}
              </div>
              <button
                type="button"
                className="btn btn-kb-green px-4"
                disabled={!open || isLocked || !selected || submitting}
                onClick={handleSubmit}
              >
                {submitting ? 'Saving…' : existing ? 'Update Prediction' : 'Submit Prediction'}
              </button>
            </div>
          </>
        )}
      </div>

      {/* History table */}
      {isAuthenticated && (
        <div className="kb-card p-3">
          <h6 className="fw-bold mb-3">Your Prediction History</h6>
          {history.length === 0 ? (
            <p className="text-muted small mb-0">
              No predictions submitted yet for this match. Make your first pick above!
            </p>
          ) : (
            <div className="table-responsive">
              <table className="table table-sm align-middle mb-0 small">
                <thead className="table-light">
                  <tr>
                    <th>Over</th>
                    <th>Your Pick</th>
                    <th>Actual</th>
                    <th>Status</th>
                    <th className="text-end">Points</th>
                  </tr>
                </thead>
                <tbody className="tabular-nums">
                  {history.map((h) => (
                    <tr key={h.id}>
                      <td className="fw-semibold">
                        Inn {h.inningsNumber} · Ov {h.displayOver}
                      </td>
                      <td>{h.predictedLabel}</td>
                      <td>
                        {h.actualRuns !== null && h.actualRuns !== undefined
                          ? `${h.actualRuns} runs (${h.actualLabel})`
                          : '—'}
                      </td>
                      <td>
                        <span
                          className={`badge rounded-pill ${
                            h.status === 'SETTLED'
                              ? h.pointsEarned === 10
                                ? 'bg-success-subtle text-success'
                                : h.pointsEarned === 3
                                ? 'bg-warning-subtle text-warning-emphasis'
                                : 'bg-secondary-subtle text-secondary'
                              : h.status === 'LOCKED'
                              ? 'bg-primary-subtle text-primary'
                              : 'bg-info-subtle text-info-emphasis'
                          }`}
                        >
                          {h.status}
                        </span>
                      </td>
                      <td className="text-end fw-bold">
                        {h.status === 'SETTLED' ? `+${h.pointsEarned}` : '—'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
