import assert from 'node:assert/strict';
import test from 'node:test';
import { toSquareIndex } from '../domain/board-square.js';
import { createRoomAwaitingBotReply } from '../domain/chess-room.js';
import { isPromotionMove } from '../domain/pawn-promotion.js';
import { describeMove } from '../ui/move-list-view.js';

function createBoardWith(piece, squareName) {
  const board = Array(64).fill('');
  board[toSquareIndex(squareName)] = piece;
  return board;
}

test('detects pawns that reach the last rank', () => {
  const whiteMove = { sourceSquareName: 'e7', targetSquareName: 'e8' };
  assert.equal(isPromotionMove(createBoardWith('wP', 'e7'), whiteMove), true);
  assert.equal(isPromotionMove(createBoardWith('wR', 'e7'), whiteMove), false);
  assert.equal(isPromotionMove(createBoardWith('bP', 'e2'),
    { sourceSquareName: 'e2', targetSquareName: 'e1' }), true);
  assert.equal(isPromotionMove(createBoardWith('wP', 'e6'),
    { sourceSquareName: 'e6', targetSquareName: 'e7' }), false);
});

test('shows the chosen piece while the bot prepares its reply', () => {
  const room = { board: createBoardWith('wP', 'e7'), moves: [], black: 'Chess Bot' };

  const updatedRoom = createRoomAwaitingBotReply(room,
    { sourceSquareName: 'e7', targetSquareName: 'e8', promotionPiece: 'N' });

  assert.equal(updatedRoom.board[toSquareIndex('e8')], 'wN');
  assert.deepEqual(updatedRoom.moves, ['e7e8n']);
});

test('describes normal moves and promotions', () => {
  assert.equal(describeMove('e2e4'), 'e2 → e4');
  assert.equal(describeMove('e7e8q'), 'e7 → e8 = ♕');
  assert.equal(describeMove(undefined), '');
});
