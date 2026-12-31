import assert from 'node:assert/strict';
import test from 'node:test';
import { toSquareIndex, toSquareName } from '../domain/board-square.js';
import { findLegalTargets } from '../domain/legal-target-finder.js';

function createBoard(piecesBySquareName) {
  const board = Array(64).fill('');
  for (const [squareName, piece] of Object.entries(piecesBySquareName)) board[toSquareIndex(squareName)] = piece;
  return board;
}

function findTargetNames(piecesBySquareName, sourceSquareName) {
  return [...findLegalTargets(createBoard(piecesBySquareName), toSquareIndex(sourceSquareName))].sort();
}

test('converts every square index to its name and back', () => {
  for (let squareIndex = 0; squareIndex < 64; squareIndex++) {
    assert.equal(toSquareIndex(toSquareName(squareIndex)), squareIndex);
  }
});

test('shows one or two squares for a pawn on its starting row', () => {
  assert.deepEqual(findTargetNames({ e1: 'wK', d2: 'wP' }, 'd2'), ['d3', 'd4']);
  assert.deepEqual(findTargetNames({ e1: 'wK', d2: 'wP', d4: 'bN' }, 'd2'), ['d3']);
  assert.deepEqual(findTargetNames({ e1: 'wK', d2: 'wP', d3: 'bN' }, 'd2'), []);
});

test('shows diagonal pawn captures', () => {
  assert.deepEqual(findTargetNames({ h1: 'wK', d4: 'wP', c5: 'bN', d5: 'bP', e5: 'wN' }, 'd4'), ['c5']);
});

test('stops sliding pieces at the first piece in their path', () => {
  assert.deepEqual(findTargetNames({ h8: 'wK', a1: 'wR', a3: 'wP', c1: 'bN' }, 'a1'), ['a2', 'b1', 'c1']);
});

test('lets knights jump over other pieces', () => {
  assert.deepEqual(findTargetNames({ h8: 'wK', a1: 'wN', a2: 'wP', b1: 'wR', b2: 'wP' }, 'a1'), ['b3', 'c2']);
});

test('hides moves that expose the own king', () => {
  assert.deepEqual(findTargetNames({ e1: 'wK', e2: 'wN', e8: 'bR' }, 'e2'), []);
  assert.deepEqual(findTargetNames({ a1: 'wK', b8: 'bR' }, 'a1'), ['a2']);
});
