import assert from 'node:assert/strict';
import test from 'node:test';
import { describeRoomAction } from '../ui/room-list-view.js';

const waitingRoom = { white: 'ana', black: null, status: 'WAITING' };

test('offers players to return to their own unfinished rooms', () => {
  assert.equal(describeRoomAction(waitingRoom, 'Ana'), 'Volver');
  assert.equal(describeRoomAction({ ...waitingRoom, black: 'beto', status: 'ACTIVE' }, 'beto'), 'Volver');
});

test('offers other players to join or watch', () => {
  assert.equal(describeRoomAction(waitingRoom, 'beto'), 'Unirse');
  assert.equal(describeRoomAction({ ...waitingRoom, black: 'beto', status: 'ACTIVE' }, 'carla'), 'Ver');
  assert.equal(describeRoomAction({ ...waitingRoom, black: 'beto', status: 'FINISHED' }, 'ana'), 'Ver');
});
