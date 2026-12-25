export const PREDICTION_OPTIONS = [
  {
    key: 'ZERO_TO_FIVE',
    label: '0–5 runs',
    shortLabel: '0–5',
    description: 'Tight over, dot balls or a wicket',
  },
  {
    key: 'SIX_TO_TEN',
    label: '6–10 runs',
    shortLabel: '6–10',
    description: 'Steady scoring, singles & a boundary',
  },
  {
    key: 'ELEVEN_PLUS',
    label: '11+ runs',
    shortLabel: '11+',
    description: 'Explosive over with big hits',
  },
];

export const PREDICTION_SCORING_RULES = [
  { label: 'Exact match', points: 10, variant: 'success' },
  { label: 'Adjacent range', points: 3, variant: 'warning' },
  { label: 'Incorrect', points: 0, variant: 'secondary' },
];
