const SQUARES_ON_BOARD = 64;

/** Lists the squares in drawing order, so the pieces of the viewing side end up at the bottom. */
export function listSquareIndexesInViewingOrder(isSeenFromBlackSide) {
  const squareIndexes = Array.from({ length: SQUARES_ON_BOARD }, (_, squareIndex) => squareIndex);
  return isSeenFromBlackSide ? squareIndexes.reverse() : squareIndexes;
}
