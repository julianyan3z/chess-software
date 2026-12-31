import { columnOf, rowOf } from './board-square.js';

const SQUARES_PER_SIDE = 8;

/** The displacement of a piece between two board positions. */
export class PieceMovement {
  constructor(sourceIndex, targetIndex) {
    this.sourceIndex = sourceIndex;
    this.targetIndex = targetIndex;
    this.rowChange = rowOf(targetIndex) - rowOf(sourceIndex);
    this.columnChange = columnOf(targetIndex) - columnOf(sourceIndex);
    this.rowDistance = Math.abs(this.rowChange);
    this.columnDistance = Math.abs(this.columnChange);
  }

  isStraight() {
    return this.rowChange === 0 || this.columnChange === 0;
  }

  isDiagonal() {
    return this.rowDistance === this.columnDistance;
  }

  hasClearPath(board) {
    const indexStep = Math.sign(this.rowChange) * SQUARES_PER_SIDE + Math.sign(this.columnChange);
    for (let index = this.sourceIndex + indexStep; index !== this.targetIndex; index += indexStep) {
      if (board[index]) return false;
    }
    return true;
  }
}
