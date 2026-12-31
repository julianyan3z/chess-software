import { SessionExpiredError } from '../ports/session-expired-error.js';

const UNAUTHORIZED_STATUS = 401;

/** Sends the frontend's API requests and adds the current session token. */
export function createHttpApi(getToken) {
  async function send(path, options = {}) {
    const token = getToken();
    const headers = {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers
    };
    const response = await fetch(`/api${path}`, { ...options, headers });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok) {
      const errorMessage = payload.error || `Error HTTP ${response.status}`;
      throw response.status === UNAUTHORIZED_STATUS
        ? new SessionExpiredError(errorMessage)
        : new Error(errorMessage);
    }
    return payload;
  }

  return {
    get(path) {
      return send(path);
    },
    post(path, body = {}) {
      return send(path, { method: 'POST', body: JSON.stringify(body) });
    }
  };
}
