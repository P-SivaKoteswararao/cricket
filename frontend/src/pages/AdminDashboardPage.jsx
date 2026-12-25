import { useCallback, useEffect, useState } from 'react';
import {
  Activity,
  Play,
  Square,
  StepForward,
  RotateCcw,
  ShieldCheck,
  Users,
  Database,
  MessageCircle,
  RefreshCw,
} from 'lucide-react';
import { adminApi } from '../api/adminApi';
import { DEMO_MATCH_ID } from '../constants/config';
import { useToast } from '../context/ToastContext';
import { StatusBadge, LoadingSkeleton } from '../components/common/CommonUi';
import { getBallBadgeClass } from '../utils/cricket';
import { extractApiError, formatTimeWithSeconds } from '../utils/formatters';

export default function AdminDashboardPage() {
  const { addToast } = useToast();
  const [overview, setOverview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState(null);

  const load = useCallback(async (showSpinner = false) => {
    if (showSpinner) setLoading(true);
    setError(null);
    try {
      const data = await adminApi.getOverview();
      setOverview(data);
    } catch (err) {
      setError(extractApiError(err, 'Unable to load admin overview.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load(true);
    const timer = window.setInterval(() => load(false), 3500);
    return () => window.clearInterval(timer);
  }, [load]);

  const runAction = async (actionFn, successMsg) => {
    setBusy(true);
    try {
      await actionFn();
      addToast(successMsg, 'success');
      await load(false);
    } catch (err) {
      addToast(extractApiError(err, 'Admin action failed.'), 'error');
    } finally {
      setBusy(false);
    }
  };

  if (loading && !overview) {
    return (
      <div className="container py-4">
        <LoadingSkeleton rows={4} height={100} />
      </div>
    );
  }

  if (error && !overview) {
    return (
      <div className="container py-4">
        <div className="alert alert-danger">{error}</div>
      </div>
    );
  }

  const demoMatch = overview?.matches?.find((m) => m.id === DEMO_MATCH_ID);

  return (
    <div className="container py-4">
      <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-4">
        <div>
          <h1 className="h4 fw-bold mb-1 d-flex align-items-center gap-2">
            <ShieldCheck size={24} style={{ color: '#00A86B' }} />
            Admin Operations Dashboard
          </h1>
          <p className="text-muted small mb-0">
            Control demo match simulation, monitor WebSocket connections, and inspect live ball generation.
          </p>
        </div>
        <button
          type="button"
          className="btn btn-outline-secondary btn-sm d-inline-flex align-items-center gap-1"
          onClick={() => load(false)}
        >
          <RefreshCw size={14} />
          Refresh
        </button>
      </div>

      {/* KPI cards */}
      <div className="row g-3 mb-4">
        <div className="col-6 col-lg-3">
          <div className="kb-card p-3">
            <div className="d-flex align-items-center justify-content-between text-muted small mb-1">
              <span>Connected WS Clients</span>
              <Users size={16} style={{ color: '#00A86B' }} />
            </div>
            <div className="fs-3 fw-bold tabular-nums">{overview?.connectedClientsCount ?? 0}</div>
          </div>
        </div>
        <div className="col-6 col-lg-3">
          <div className="kb-card p-3">
            <div className="d-flex align-items-center justify-content-between text-muted small mb-1">
              <span>Total Balls Generated</span>
              <Activity size={16} style={{ color: '#101B35' }} />
            </div>
            <div className="fs-3 fw-bold tabular-nums">{overview?.totalBallsGenerated ?? 0}</div>
          </div>
        </div>
        <div className="col-6 col-lg-3">
          <div className="kb-card p-3">
            <div className="d-flex align-items-center justify-content-between text-muted small mb-1">
              <span>Registered Users</span>
              <Database size={16} style={{ color: '#00A86B' }} />
            </div>
            <div className="fs-3 fw-bold tabular-nums">{overview?.totalUsers ?? 0}</div>
          </div>
        </div>
        <div className="col-6 col-lg-3">
          <div className="kb-card p-3">
            <div className="d-flex align-items-center justify-content-between text-muted small mb-1">
              <span>Chat Messages</span>
              <MessageCircle size={16} style={{ color: '#101B35' }} />
            </div>
            <div className="fs-3 fw-bold tabular-nums">{overview?.totalChatMessages ?? 0}</div>
          </div>
        </div>
      </div>

      {/* Simulation Controls */}
      {demoMatch && (
        <div className="kb-card p-3 p-md-4 mb-4">
          <div className="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-3">
            <div>
              <div className="d-flex align-items-center gap-2 mb-1">
                <h2 className="h5 fw-bold mb-0">Demo Match Simulator ({demoMatch.id})</h2>
                <StatusBadge status={demoMatch.status} />
                <span className={`badge rounded-pill ${demoMatch.simulationEnabled ? 'bg-success-subtle text-success' : 'bg-secondary-subtle text-secondary'}`}>
                  {demoMatch.simulationEnabled ? 'Auto-Running' : 'Paused'}
                </span>
              </div>
              <p className="text-muted small mb-0 tabular-nums">
                {demoMatch.title} · Seq #{demoMatch.lastSeq} · Interval: {overview.simulatorIntervalMs}ms · AI Provider: <strong>{overview.activeAiProvider}</strong>
                {overview.lastBallGeneratedAt && ` · Last ball: ${formatTimeWithSeconds(overview.lastBallGeneratedAt)}`}
              </p>
            </div>

            <div className="d-flex flex-wrap gap-2">
              <button
                type="button"
                className="btn btn-kb-green btn-sm d-inline-flex align-items-center gap-1"
                disabled={busy || demoMatch.simulationEnabled}
                onClick={() => runAction(() => adminApi.startSimulation(DEMO_MATCH_ID), 'Simulation started!')}
              >
                <Play size={14} /> Start
              </button>
              <button
                type="button"
                className="btn btn-danger btn-sm d-inline-flex align-items-center gap-1"
                disabled={busy || !demoMatch.simulationEnabled}
                onClick={() => runAction(() => adminApi.stopSimulation(DEMO_MATCH_ID), 'Simulation paused.')}
              >
                <Square size={14} /> Stop
              </button>
              <button
                type="button"
                className="btn btn-kb-navy btn-sm d-inline-flex align-items-center gap-1"
                disabled={busy}
                onClick={() => runAction(() => adminApi.stepBall(DEMO_MATCH_ID), 'Generated next delivery.')}
              >
                <StepForward size={14} /> Step 1 Ball
              </button>
              <button
                type="button"
                className="btn btn-outline-secondary btn-sm d-inline-flex align-items-center gap-1"
                disabled={busy}
                onClick={() => runAction(() => adminApi.resetCycle(DEMO_MATCH_ID), 'Started fresh simulation cycle.')}
              >
                <RotateCcw size={14} /> New Cycle
              </button>
            </div>
          </div>

          <div className="row g-2 small tabular-nums">
            <div className="col-md-4">
              <div className="bg-light rounded-3 p-2 px-3">
                <div className="text-muted">Innings 1 ({demoMatch.teamAShortName})</div>
                <div className="fw-bold fs-6">{demoMatch.innings1Runs}/{demoMatch.innings1Wickets} ({demoMatch.innings1Overs})</div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="bg-light rounded-3 p-2 px-3">
                <div className="text-muted">Innings 2 ({demoMatch.teamBShortName})</div>
                <div className="fw-bold fs-6">{demoMatch.innings2Runs}/{demoMatch.innings2Wickets} ({demoMatch.innings2Overs})</div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="bg-light rounded-3 p-2 px-3">
                <div className="text-muted">Current Cycle / Pending Picks</div>
                <div className="fw-bold fs-6">Cycle #{demoMatch.cycleNumber} · {overview.pendingPredictions} pending</div>
              </div>
            </div>
          </div>
        </div>
      )}

      <div className="row g-3">
        {/* Recent Ball Generation Monitoring */}
        <div className="col-lg-7">
          <div className="kb-card overflow-hidden h-100">
            <div className="p-3 border-bottom fw-bold small text-uppercase text-muted">
              Recent Ball Generation Stream
            </div>
            <div className="table-responsive">
              <table className="table table-sm table-hover align-middle mb-0 small">
                <thead className="table-light">
                  <tr>
                    <th className="ps-3">Seq</th>
                    <th>Over</th>
                    <th>Ball</th>
                    <th>Score</th>
                    <th>AI Status</th>
                    <th className="pe-3 text-end">Time</th>
                  </tr>
                </thead>
                <tbody className="tabular-nums">
                  {(overview?.recentDemoBalls || []).map((b) => (
                    <tr key={b.seq}>
                      <td className="ps-3 fw-bold">#{b.seq}</td>
                      <td>{b.overBallLabel}</td>
                      <td>
                        <span className={getBallBadgeClass(b.badge)} style={{ minWidth: 28, height: 28, fontSize: '0.7rem' }}>
                          {b.badge}
                        </span>
                      </td>
                      <td>{b.teamScore}/{b.teamWickets}</td>
                      <td>
                        <span className={`badge rounded-pill ${b.commentaryStatus === 'READY' ? 'bg-success-subtle text-success' : b.commentaryStatus === 'FALLBACK' ? 'bg-info-subtle text-info-emphasis' : 'bg-warning-subtle text-warning-emphasis'}`}>
                          {b.commentaryStatus}
                        </span>
                      </td>
                      <td className="pe-3 text-end text-muted">{formatTimeWithSeconds(b.eventTimestamp)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>

        {/* Connected WebSocket Clients */}
        <div className="col-lg-5">
          <div className="kb-card overflow-hidden h-100">
            <div className="p-3 border-bottom fw-bold small text-uppercase text-muted">
              Connected WebSocket Sessions ({overview?.connectedClients?.length || 0})
            </div>
            {overview?.connectedClients?.length ? (
              <div className="table-responsive">
                <table className="table table-sm align-middle mb-0 small">
                  <thead className="table-light">
                    <tr>
                      <th className="ps-3">User</th>
                      <th>Match</th>
                      <th className="pe-3 text-end">Last Seq</th>
                    </tr>
                  </thead>
                  <tbody className="tabular-nums">
                    {overview.connectedClients.map((c) => (
                      <tr key={c.sessionId}>
                        <td className="ps-3 fw-semibold">{c.username}</td>
                        <td>{c.matchId}</td>
                        <td className="pe-3 text-end">#{c.lastSentSeq}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <div className="p-4 text-center text-muted small">
                No active WebSocket spectators connected right now.
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
