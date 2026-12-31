import assert from 'node:assert/strict';
import test from 'node:test';
import { describeRoomStatus, describeTurn } from '../ui/room-descriptions.js';

const activeRoom = { status: 'ACTIVE', turn: 'WHITE', currentPlayer: 'ana', check: false };

test('describes the status of a room', () => {
  assert.equal(describeRoomStatus({ status: 'WAITING' }), 'Esperando rival');
  assert.equal(describeRoomStatus(activeRoom), 'En curso');
  assert.equal(describeRoomStatus({ ...activeRoom, check: true }), 'Jaque');
  assert.equal(describeRoomStatus({ status: 'FINISHED', finishReason: 'CHECKMATE' }), 'Jaque mate');
  assert.equal(describeRoomStatus({ status: 'FINISHED', finishReason: 'TIMEOUT' }), 'Partida terminada');
});

test('tells each player whose turn it is', () => {
  assert.equal(describeTurn(activeRoom, 'Ana'), 'Te toca mover. Selecciona una pieza.');
  assert.equal(describeTurn(activeRoom, 'beto'), 'Juega ana (blancas).');
  assert.equal(describeTurn({ ...activeRoom, check: true, checkedPlayer: 'ana' }, 'ana'), '¡Jaque al rey de ana!');
});
