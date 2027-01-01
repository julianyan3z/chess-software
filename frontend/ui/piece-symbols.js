/** Makes browsers draw the pawn as text, with the piece colour, instead of as an emoji. */
const TEXT_PRESENTATION = '\uFE0E';

/** Solid symbols: the colour of each side comes from the style sheet. */
const SYMBOLS_BY_PIECE_TYPE = { P: `♟${TEXT_PRESENTATION}`, R: '♜', N: '♞', B: '♝', Q: '♛', K: '♚' };

export function findPieceSymbol(pieceType) {
  return SYMBOLS_BY_PIECE_TYPE[pieceType.toUpperCase()] || '';
}
