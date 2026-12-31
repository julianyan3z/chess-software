import { toSquareIndex, toSquareName } from './board-square.js';
import { isPieceOfCurrentTurn, isPlayerTurn } from './chess-room.js';
import { findLegalTargets } from './legal-target-finder.js';

/** Remembers the selected piece and the squares it can move to. */
export class PieceSelection {
  constructor() {
    this.clear();
  }

  clear() {
    this.selectedSquareName = null;
    this.targetSquareNames = new Set();
  }

  /** Keeps the selection after an update only if that piece can still be moved. */
  refresh(room, playerNickname) {
    if (!this.selectedSquareName) return;
    const selectedIndex = toSquareIndex(this.selectedSquareName);
    if (isPlayerTurn(room, playerNickname) && isPieceOfCurrentTurn(room, room.board[selectedIndex])) {
      this.selectPiece(room, selectedIndex);
    } else {
      this.clear();
    }
  }

  /** Updates the selection and returns the move completed by this square, or null. */
  chooseSquare(room, squareIndex) {
    const squareName = toSquareName(squareIndex);
    if (squareName === this.selectedSquareName) {
      this.clear();
      return null;
    }
    if (isPieceOfCurrentTurn(room, room.board[squareIndex])) {
      this.selectPiece(room, squareIndex);
      return null;
    }
    if (!this.targetSquareNames.has(squareName)) return null;
    const completedMove = { sourceSquareName: this.selectedSquareName, targetSquareName: squareName };
    this.clear();
    return completedMove;
  }

  selectPiece(room, squareIndex) {
    this.selectedSquareName = toSquareName(squareIndex);
    this.targetSquareNames = findLegalTargets(room.board, squareIndex);
  }
}
