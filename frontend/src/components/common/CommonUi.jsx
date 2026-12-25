export function TeamCrest({ shortName, color = '#101B35', size = 40 }) {
  return (
    <span
      className="team-crest"
      style={{
        width: size,
        height: size,
        backgroundColor: color,
        fontSize: Math.max(10, Math.round(size * 0.3)),
      }}
      aria-hidden="true"
    >
      {(shortName || 'TM').slice(0, 3).toUpperCase()}
    </span>
  );
}

export function StatusBadge({ status }) {
  if (status === 'LIVE') {
    return (
      <span className="badge rounded-pill d-inline-flex align-items-center gap-1 px-2 py-1" style={{ backgroundColor: 'rgba(239,68,68,0.14)', color: '#dc2626', fontSize: '0.72rem' }}>
        <span className="live-dot" />
        LIVE
      </span>
    );
  }
  if (status === 'INNINGS_BREAK') {
    return (
      <span className="badge rounded-pill bg-warning-subtle text-warning-emphasis px-2 py-1" style={{ fontSize: '0.72rem' }}>
        INNINGS BREAK
      </span>
    );
  }
  if (status === 'COMPLETED') {
    return (
      <span className="badge rounded-pill bg-secondary-subtle text-secondary px-2 py-1" style={{ fontSize: '0.72rem' }}>
        COMPLETED
      </span>
    );
  }
  return (
    <span className="badge rounded-pill bg-primary-subtle text-primary px-2 py-1" style={{ fontSize: '0.72rem' }}>
      UPCOMING
    </span>
  );
}

export function ConnectionIndicator({ status, replayedCount = 0 }) {
  const map = {
    connected: { label: 'Live WS', cls: 'bg-success-subtle text-success', dot: '#00A86B' },
    connecting: { label: 'Connecting…', cls: 'bg-warning-subtle text-warning-emphasis', dot: '#f59e0b' },
    reconnecting: { label: 'Reconnecting…', cls: 'bg-warning-subtle text-warning-emphasis', dot: '#f59e0b' },
    disconnected: { label: 'Offline', cls: 'bg-danger-subtle text-danger', dot: '#dc2626' },
  };
  const info = map[status] || map.disconnected;

  return (
    <span className={`badge rounded-pill d-inline-flex align-items-center gap-1 px-2 py-1 ${info.cls}`} style={{ fontSize: '0.72rem' }} title="WebSocket real-time stream status">
      <span style={{ width: 7, height: 7, borderRadius: '50%', backgroundColor: info.dot, display: 'inline-block' }} />
      {info.label}
      {replayedCount > 0 && status === 'connected' ? ` · ${replayedCount} replayed` : ''}
    </span>
  );
}

export function LoadingSkeleton({ rows = 3, height = 90 }) {
  return (
    <div className="d-flex flex-column gap-3" aria-busy="true" aria-label="Loading content">
      {Array.from({ length: rows }).map((_, i) => (
        <div key={i} className="kb-skeleton" style={{ height }} />
      ))}
    </div>
  );
}

export function EmptyState({ icon: Icon, title, description, action }) {
  return (
    <div className="text-center py-5 px-3">
      {Icon && <Icon size={36} className="text-muted mb-2 opacity-75" />}
      <h6 className="fw-bold mb-1">{title}</h6>
      {description && <p className="text-muted small mb-3">{description}</p>}
      {action}
    </div>
  );
}
