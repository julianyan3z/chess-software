/** Keeps the authenticated player. The token also stays in memory so each tab can use its own account. */
export class PlayerSession {
  constructor(sessionTokenStorage) {
    this.sessionTokenStorage = sessionTokenStorage;
    this.token = sessionTokenStorage.readToken();
    this.player = null;
  }

  hasToken() {
    return Boolean(this.token);
  }

  open({ token, player }) {
    this.token = token;
    this.player = player;
    this.sessionTokenStorage.saveToken(token);
  }

  resumeAs(player) {
    this.player = player;
  }

  close() {
    this.token = null;
    this.player = null;
    this.sessionTokenStorage.removeToken();
  }
}
