const SQUARES_PER_SIDE = 8;
const FIRST_FILE_LETTER_CODE = 'a'.charCodeAt(0);

/** Board positions go from 0 (a8) to 63 (h1). */
export function toSquareName(squareIndex) {
  const fileLetter = String.fromCharCode(FIRST_FILE_LETTER_CODE + columnOf(squareIndex));
  return `${fileLetter}${SQUARES_PER_SIDE - rowOf(squareIndex)}`;
}

export function toSquareIndex(squareName) {
  const column = squareName.charCodeAt(0) - FIRST_FILE_LETTER_CODE;
  const row = SQUARES_PER_SIDE - Number(squareName[1]);
  return row * SQUARES_PER_SIDE + column;
}

export function rowOf(squareIndex) {
  return Math.floor(squareIndex / SQUARES_PER_SIDE);
}

export function columnOf(squareIndex) {
  return squareIndex % SQUARES_PER_SIDE;
}
