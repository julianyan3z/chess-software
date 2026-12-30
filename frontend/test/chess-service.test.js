import assert from 'node:assert/strict';
import test from 'node:test';
import { ChessService } from '../application/chess-service.js';
import { ChessServicePort } from '../ports/chess-service-port.js';

class FakeChessServicePort extends ChessServicePort {
  constructor(room) {
    super();
    this.room = room;
    this.joinCalls = [];
    this.moveCalls = [];
  }

  async getRoom() {
    return this.room;
  }

  async joinRoom(code) {
    this.joinCalls.push(code);
    return { ...this.room, black: 'second-player' };
  }

  async playMove(code, from, to) {
    this.moveCalls.push({ code, from, to });
    return { ...this.room, moves: [`${from}${to}`] };
  }
}

test('joins a waiting room through the port', async () => {
  const port = new FakeChessServicePort({ code: 'ABC123', white: 'room-creator', black: null });
  const service = new ChessService(port);

  const room = await service.joinRoom('ABC123', 'second-player');

  assert.deepEqual(port.joinCalls, ['ABC123']);
  assert.equal(room.black, 'second-player');
});

test('does not join a room that already has two players', async () => {
  const port = new FakeChessServicePort({ code: 'ABC123', white: 'room-creator', black: 'second-player' });
  const service = new ChessService(port);

  const room = await service.joinRoom('ABC123', 'spectator');

  assert.deepEqual(port.joinCalls, []);
  assert.equal(room.black, 'second-player');
});

test('lets the creator reopen a waiting room without joining it', async () => {
  const port = new FakeChessServicePort({ code: 'ABC123', white: 'room-creator', black: null });
  const service = new ChessService(port);

  const room = await service.joinRoom('ABC123', 'Room-Creator');

  assert.deepEqual(port.joinCalls, []);
  assert.equal(room.black, null);
});

test('sends a move through the port and returns the updated room', async () => {
  const port = new FakeChessServicePort({ code: 'ABC123', black: 'second-player' });
  const service = new ChessService(port);

  const room = await service.playMove('ABC123', 'e2', 'e4');

  assert.deepEqual(port.moveCalls, [{ code: 'ABC123', from: 'e2', to: 'e4' }]);
  assert.deepEqual(room.moves, ['e2e4']);
});
