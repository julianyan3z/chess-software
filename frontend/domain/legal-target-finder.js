import { toSquareName } from './board-square.js';
import { PieceMovement } from './piece-movement.js';
import { allowsMovement, attacksTarget } from './piece-movement-rules.js';

/** Finds the squares a piece can move to. The backend always validates the final move. */
export function findLegalTargets(board, sourceIndex) {
  const legalTargetNames = new Set();
  if (!board[sourceIndex]) return legalTargetNames;
  board.forEach((_, targetIndex) => {
    if (isLegalMove(board, sourceIndex, targetIndex)) legalTargetNames.add(toSquareName(targetIndex));
  });
  return legalTargetNames;
}

function isLegalMove(board, sourceIndex, targetIndex) {
  const movingPiece = board[sourceIndex];
  return isTargetAvailable(movingPiece, board[targetIndex])
    && allowsMovement(board, movingPiece, new PieceMovement(sourceIndex, targetIndex))
    && keepsOwnKingSafe(board, sourceIndex, targetIndex);
}

function isTargetAvailable(movingPiece, targetPiece) {
  if (!targetPiece) return true;
  const isOwnPiece = targetPiece[0] === movingPiece[0];
  const isKing = targetPiece[1] === 'K';
  return !isOwnPiece && !isKing;
}

function keepsOwnKingSafe(board, sourceIndex, targetIndex) {
  const movingPiece = board[sourceIndex];
  const boardAfterMove = board.slice();
  boardAfterMove[targetIndex] = movingPiece;
  boardAfterMove[sourceIndex] = '';
  const ownColor = movingPiece[0];
  const kingIndex = boardAfterMove.indexOf(`${ownColor}K`);
  return kingIndex >= 0 && !isAttackedByOpponent(boardAfterMove, kingIndex, ownColor);
}

function isAttackedByOpponent(board, squareIndex, ownColor) {
  return board.some((piece, attackerIndex) => piece
    && piece[0] !== ownColor
    && attacksTarget(board, piece, new PieceMovement(attackerIndex, squareIndex)));
}
