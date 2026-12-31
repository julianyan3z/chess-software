import { rowOf, toSquareIndex } from './board-square.js';

const WHITE_PROMOTION_ROW = 0;
const BLACK_PROMOTION_ROW = 7;
export const PROMOTION_PIECES = ['Q', 'R', 'B', 'N'];

export function isPromotionMove(board, { sourceSquareName, targetSquareName }) {
  const targetRow = rowOf(toSquareIndex(targetSquareName));
  const movingPiece = board[toSquareIndex(sourceSquareName)];
  return (movingPiece === 'wP' && targetRow === WHITE_PROMOTION_ROW)
    || (movingPiece === 'bP' && targetRow === BLACK_PROMOTION_ROW);
}
