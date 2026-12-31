import { createElement } from './page-elements.js';
import { findPieceSymbol } from './piece-symbols.js';

const MOVES_PER_ROW = 2;

/** Shows the moves of the game, one row for each pair of moves. */
export class MoveListView {
  constructor(moveListElement, moveCountElement) {
    this.moveListElement = moveListElement;
    this.moveCountElement = moveCountElement;
  }

  render(moves) {
    this.moveCountElement.textContent = moves.length;
    this.moveListElement.replaceChildren(...this.createRows(moves));
  }

  createRows(moves) {
    if (!moves.length) return [createElement('li', 'empty-state', 'Aún no hay movimientos.')];
    const moveRows = [];
    for (let moveIndex = 0; moveIndex < moves.length; moveIndex += MOVES_PER_ROW) {
      moveRows.push(createMoveRow(moveIndex / MOVES_PER_ROW + 1, moves[moveIndex], moves[moveIndex + 1]));
    }
    return moveRows;
  }
}

function createMoveRow(rowNumber, whiteMove, blackMove) {
  const moveRow = createElement('li');
  moveRow.append(
    createElement('span', 'move-number', `${rowNumber}.`),
    createElement('span', '', describeMove(whiteMove)),
    createElement('span', '', describeMove(blackMove)));
  return moveRow;
}

export function describeMove(move) {
  if (!move) return '';
  const promotionPiece = move.slice(4);
  const promotionDescription = promotionPiece ? ` = ${findPieceSymbol(promotionPiece)}` : '';
  return `${move.slice(0, 2)} → ${move.slice(2, 4)}${promotionDescription}`;
}
