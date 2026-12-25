export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL || '/api';

export const WS_BASE_URL =
  import.meta.env.VITE_WS_BASE_URL ||
  `${window.location.protocol === 'https:' ? 'wss:' : 'ws:'}//${window.location.host}/ws`;

export const DEMO_MATCH_ID = 'demo';

export const STORAGE_KEYS = {
  TOKEN: 'krikbuzz_jwt_token',
  USER: 'krikbuzz_user',
};
