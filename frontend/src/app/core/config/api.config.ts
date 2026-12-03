export const API_BASE_URL =
  typeof window !== 'undefined' && window.location.port === '4200'
    ? 'http://localhost:8888/api'
    : '/api';
