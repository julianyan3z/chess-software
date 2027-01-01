import assert from 'node:assert/strict';
import test from 'node:test';
import { listSquareIndexesInViewingOrder } from '../domain/board-orientation.js';
import { toSquareName } from '../domain/board-square.js';
import { isPlayingAsBlack } from '../domain/chess-room.js';

function listSquareNames(isSeenFromBlackSide) {
  return listSquareIndexesInViewingOrder(isSeenFromBlackSide).map(toSquareName);
}

test('draws the white pieces at the bottom by default', () => {
  const squareNames = listSquareNames(false);

  assert.deepEqual(squareNames.slice(0, 2), ['a8', 'b8']);
  assert.equal(squareNames.at(-1), 'h1');
});

test('draws the black pieces at the bottom when seen from their side', () => {
  const squareNames = listSquareNames(true);

  assert.deepEqual(squareNames.slice(0, 2), ['h1', 'g1']);
  assert.equal(squareNames.at(-1), 'a8');
  assert.equal(new Set(squareNames).size, 64);
});

test('only the black player sees the board from the black side', () => {
  const room = { white: 'ana', black: 'Luis' };

  assert.equal(isPlayingAsBlack(room, 'luis'), true);
  assert.equal(isPlayingAsBlack(room, 'ana'), false);
  assert.equal(isPlayingAsBlack(room, 'spectator'), false);
  assert.equal(isPlayingAsBlack({ white: 'ana', black: null }, 'ana'), false);
});
