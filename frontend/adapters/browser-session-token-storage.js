import { SessionTokenStoragePort } from '../ports/session-token-storage-port.js';

const SESSION_TOKEN_KEY = 'chess.rooms.session';

/** Keeps the session token in the browser's local storage. */
export class BrowserSessionTokenStorage extends SessionTokenStoragePort {
  readToken() {
    return localStorage.getItem(SESSION_TOKEN_KEY);
  }

  saveToken(token) {
    localStorage.setItem(SESSION_TOKEN_KEY, token);
  }

  removeToken() {
    localStorage.removeItem(SESSION_TOKEN_KEY);
  }
}
