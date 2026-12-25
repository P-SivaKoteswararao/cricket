export function getBallBadgeClass(badge) {
  const b = String(badge || '').toUpperCase();
  if (b === 'W') return 'ball-chip ball-chip-wicket';
  if (b === '6') return 'ball-chip ball-chip-six';
  if (b === '4') return 'ball-chip ball-chip-four';
  if (b.startsWith('WD') || b.startsWith('NB') || b.endsWith('LB') || b.endsWith('B')) {
    return 'ball-chip ball-chip-extra';
  }
  if (b === '0') return 'ball-chip ball-chip-dot';
  return 'ball-chip ball-chip-run';
}

export function getMatchStatusLabel(status) {
  switch (status) {
    case 'LIVE':
      return 'LIVE';
    case 'INNINGS_BREAK':
      return 'INNINGS BREAK';
    case 'COMPLETED':
      return 'COMPLETED';
    case 'UPCOMING':
    default:
      return 'UPCOMING';
  }
}

export function formatScore(runs, wickets, overs) {
  return `${runs ?? 0}/${wickets ?? 0} (${overs ?? '0.0'})`;
}
