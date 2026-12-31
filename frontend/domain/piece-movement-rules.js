import { rowOf } from './board-square.js';

const WHITE_PAWN_STARTING_ROW = 6;
const BLACK_PAWN_STARTING_ROW = 1;

const rookRule = (board, movement) => movement.isStraight() && movement.hasClearPath(board);
const bishopRule = (board, movement) => movement.isDiagonal() && movement.hasClearPath(board);
const queenRule = (board, movement) => rookRule(board, movement) || bishopRule(board, movement);
const knightRule = (board, movement) => movement.rowDistance * movement.columnDistance === 2;
const kingRule = (board, movement) => Math.max(movement.rowDistance, movement.columnDistance) === 1;

const commonRulesByPieceType = { R: rookRule, B: bishopRule, Q: queenRule, N: knightRule, K: kingRule };

/** Tells whether the piece can move to the target, without considering the safety of its king. */
export function allowsMovement(board, piece, movement) {
  return isPawn(piece)
    ? pawnCanMove(board, piece, movement)
    : commonRulesByPieceType[piece[1]](board, movement);
}

/** Tells whether the piece threatens the target. Only pawns attack differently from how they move. */
export function attacksTarget(board, piece, movement) {
  return isPawn(piece)
    ? pawnAttacks(piece, movement)
    : commonRulesByPieceType[piece[1]](board, movement);
}

function isPawn(piece) {
  return piece[1] === 'P';
}

function pawnForwardStep(pawn) {
  return pawn[0] === 'w' ? -1 : 1;
}

function pawnAttacks(pawn, movement) {
  return movement.columnDistance === 1 && movement.rowChange === pawnForwardStep(pawn);
}

function pawnCanMove(board, pawn, movement) {
  const isTargetOccupied = Boolean(board[movement.targetIndex]);
  if (isTargetOccupied) return pawnAttacks(pawn, movement);
  if (movement.columnChange !== 0) return false;
  return movement.rowChange === pawnForwardStep(pawn) || isInitialDoubleAdvance(board, pawn, movement);
}

function isInitialDoubleAdvance(board, pawn, movement) {
  const startingRow = pawn[0] === 'w' ? WHITE_PAWN_STARTING_ROW : BLACK_PAWN_STARTING_ROW;
  return rowOf(movement.sourceIndex) === startingRow
    && movement.rowChange === 2 * pawnForwardStep(pawn)
    && movement.hasClearPath(board);
}
