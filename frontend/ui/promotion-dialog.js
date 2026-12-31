import { PROMOTION_PIECES } from '../domain/pawn-promotion.js';
import { createElement } from './page-elements.js';
import { findPieceSymbol } from './piece-symbols.js';

const NAMES_BY_PIECE_TYPE = { Q: 'Dama', R: 'Torre', B: 'Alfil', N: 'Caballo' };

/** Asks which piece replaces a pawn that reaches the last rank. */
export class PromotionDialog {
  constructor(dialogElement, optionsElement) {
    this.dialogElement = dialogElement;
    optionsElement.replaceChildren(...PROMOTION_PIECES.map(pieceType => this.createOption(pieceType)));
  }

  createOption(pieceType) {
    const optionButton = createElement('button', 'promotion-option', findPieceSymbol(pieceType));
    optionButton.type = 'button';
    optionButton.append(createElement('span', '', NAMES_BY_PIECE_TYPE[pieceType]));
    optionButton.addEventListener('click', () => this.dialogElement.close(pieceType));
    return optionButton;
  }

  /** Returns the chosen piece type, or null when the player cancels the move. */
  askForPiece() {
    this.dialogElement.returnValue = '';
    this.dialogElement.showModal();
    return new Promise(resolve => {
      this.dialogElement.addEventListener('close',
        () => resolve(this.dialogElement.returnValue || null), { once: true });
    });
  }

  cancel() {
    if (this.dialogElement.open) this.dialogElement.close('');
  }
}
