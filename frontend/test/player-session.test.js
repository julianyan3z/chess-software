import assert from 'node:assert/strict';
import test from 'node:test';
import { PlayerSession } from '../application/player-session.js';
import { SessionTokenStoragePort } from '../ports/session-token-storage-port.js';

class InMemorySessionTokenStorage extends SessionTokenStoragePort {
  constructor(token = null) {
    super();
    this.token = token;
  }

  readToken() { return this.token; }
  saveToken(token) { this.token = token; }
  removeToken() { this.token = null; }
}

test('remembers the token when the session is opened', () => {
  const sessionTokenStorage = new InMemorySessionTokenStorage();
  const playerSession = new PlayerSession(sessionTokenStorage);

  playerSession.open({ token: 'new-token', player: { nickname: 'ana' } });

  assert.equal(sessionTokenStorage.token, 'new-token');
  assert.equal(playerSession.player.nickname, 'ana');
});

test('forgets the player and the token when the session is closed', () => {
  const sessionTokenStorage = new InMemorySessionTokenStorage('saved-token');
  const playerSession = new PlayerSession(sessionTokenStorage);
  assert.equal(playerSession.hasToken(), true);

  playerSession.close();

  assert.equal(playerSession.hasToken(), false);
  assert.equal(playerSession.player, null);
  assert.equal(sessionTokenStorage.token, null);
});
