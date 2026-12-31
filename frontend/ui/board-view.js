import { columnOf, rowOf, toSquareName } from '../domain/board-square.js';
import { createElement } from './page-elements.js';

const SYMBOLS_BY_PIECE_TYPE = { P: '♙', R: '♖', N: '♘', B: '♗', Q: '♕', K: '♔' };

/** Draws the chessboard and reports which square the player clicks. */
export class BoardView {
  constructor(boardElement, onSquareClicked) {
    this.boardElement = boardElement;
    this.onSquareClicked = onSquareClicked;
  }

  render(board, pieceSelection) {
    this.boardElement.replaceChildren(...board.map(
      (piece, squareIndex) => this.createSquare(piece, squareIndex, pieceSelection)));
  }

  createSquare(piece, squareIndex, pieceSelection) {
    const squareName = toSquareName(squareIndex);
    const squareButton = createElement('button', `square ${squareColorClass(squareIndex)}`);
    squareButton.type = 'button';
    squareButton.setAttribute('aria-label', describeSquare(squareName, piece));
    if (squareName === pieceSelection.selectedSquareName) squareButton.classList.add('selected');
    if (pieceSelection.targetSquareNames.has(squareName)) squareButton.classList.add(piece ? 'capture' : 'target');
    if (piece) squareButton.append(createPieceSymbol(piece));
    squareButton.addEventListener('click', () => this.onSquareClicked(squareIndex));
    return squareButton;
  }
}

function squareColorClass(squareIndex) {
  return (rowOf(squareIndex) + columnOf(squareIndex)) % 2 ? 'dark' : 'light';
}

function createPieceSymbol(piece) {
  const pieceColorClass = piece[0] === 'w' ? 'piece-white' : 'piece-black';
  return createElement('span', pieceColorClass, SYMBOLS_BY_PIECE_TYPE[piece[1]] || '');
}

function describeSquare(squareName, piece) {
  if (!piece) return squareName;
  const pieceColorName = piece[0] === 'w' ? 'blanca' : 'negra';
  return `${squareName} ${pieceColorName} ${piece[1]}`;
}
