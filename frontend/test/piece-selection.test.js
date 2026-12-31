import assert from 'node:assert/strict';
import test from 'node:test';
import { toSquareIndex } from '../domain/board-square.js';
import { PieceSelection } from '../domain/piece-selection.js';

function createActiveRoom() {
  const board = Array(64).fill('');
  board[toSquareIndex('e1')] = 'wK';
  board[toSquareIndex('e2')] = 'wP';
  board[toSquareIndex('d2')] = 'wP';
  board[toSquareIndex('e8')] = 'bK';
  return { board, status: 'ACTIVE', turn: 'WHITE', currentPlayer: 'White-Player' };
}

test('completes a move after choosing a piece and one of its targets', () => {
  const pieceSelection = new PieceSelection();
  const room = createActiveRoom();

  assert.equal(pieceSelection.chooseSquare(room, toSquareIndex('e2')), null);
  assert.deepEqual([...pieceSelection.targetSquareNames].sort(), ['e3', 'e4']);
  assert.deepEqual(pieceSelection.chooseSquare(room, toSquareIndex('e4')),
    { sourceSquareName: 'e2', targetSquareName: 'e4' });
  assert.equal(pieceSelection.selectedSquareName, null);
});

test('ignores rival pieces and squares that are not targets', () => {
  const pieceSelection = new PieceSelection();
  const room = createActiveRoom();

  assert.equal(pieceSelection.chooseSquare(room, toSquareIndex('e8')), null);
  assert.equal(pieceSelection.selectedSquareName, null);
  pieceSelection.chooseSquare(room, toSquareIndex('e2'));
  assert.equal(pieceSelection.chooseSquare(room, toSquareIndex('a5')), null);
  assert.equal(pieceSelection.selectedSquareName, 'e2');
});

test('changes to another own piece and clears it when chosen twice', () => {
  const pieceSelection = new PieceSelection();
  const room = createActiveRoom();

  pieceSelection.chooseSquare(room, toSquareIndex('e2'));
  pieceSelection.chooseSquare(room, toSquareIndex('d2'));
  assert.equal(pieceSelection.selectedSquareName, 'd2');
  pieceSelection.chooseSquare(room, toSquareIndex('d2'));
  assert.equal(pieceSelection.selectedSquareName, null);
});

test('keeps the selection after an update only during the player turn', () => {
  const pieceSelection = new PieceSelection();
  const room = createActiveRoom();
  pieceSelection.chooseSquare(room, toSquareIndex('e2'));

  pieceSelection.refresh(room, 'white-player');
  assert.equal(pieceSelection.selectedSquareName, 'e2');
  pieceSelection.refresh({ ...room, turn: 'BLACK', currentPlayer: 'black-player' }, 'white-player');
  assert.equal(pieceSelection.selectedSquareName, null);
});
