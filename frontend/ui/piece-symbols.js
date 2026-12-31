const SYMBOLS_BY_PIECE_TYPE = { P: '♙', R: '♖', N: '♘', B: '♗', Q: '♕', K: '♔' };

export function findPieceSymbol(pieceType) {
  return SYMBOLS_BY_PIECE_TYPE[pieceType.toUpperCase()] || '';
}
