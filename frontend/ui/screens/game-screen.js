import { ChessClock } from '../../domain/chess-clock.js';
import {
  createRoomAwaitingBotReply, hasPositionChanged, isBotAboutToReply, isPlayerTurn, isPlayingAsBlack
} from '../../domain/chess-room.js';
import { isPromotionMove } from '../../domain/pawn-promotion.js';
import { PieceSelection } from '../../domain/piece-selection.js';
import { SessionExpiredError } from '../../ports/session-expired-error.js';
import { BoardView } from '../board-view.js';
import { ClockView } from '../clock-view.js';
import { MoveListView } from '../move-list-view.js';
import { findElement } from '../page-elements.js';
import { PromotionDialog } from '../promotion-dialog.js';
import { describeRoomStatus, describeTurn } from '../room-descriptions.js';

const CLOCK_REFRESH_MILLIS = 1000;
const ROOM_REFRESH_MILLIS = 2500;
const COPIED_LABEL_MILLIS = 1500;

/** Shows the open room and sends the player's moves. */
export class GameScreen {
  constructor({ chessService, playerSession, screenNavigator, onExit, onSessionExpired }) {
    this.chessService = chessService;
    this.playerSession = playerSession;
    this.screenNavigator = screenNavigator;
    this.onExit = onExit;
    this.onSessionExpired = onSessionExpired;
    this.room = null;
    this.isWaitingForBot = false;
    this.pieceSelection = new PieceSelection();
    this.chessClock = new ChessClock();
    this.findGameElements();
    this.listenToPlayer();
    this.startRefreshing();
  }

  findGameElements() {
    this.statusElement = findElement('game-status');
    this.turnMessageElement = findElement('turn-message');
    this.copyCodeButton = findElement('copy-code');
    this.boardColumnElement = findElement('board-column');
    this.boardView = new BoardView(findElement('board'), squareIndex => this.chooseSquare(squareIndex));
    this.clockView = new ClockView(findElement('white-clock'), findElement('black-clock'));
    this.promotionDialog = new PromotionDialog(
      findElement('promotion-dialog'), findElement('promotion-options'));
    this.moveListView = new MoveListView(findElement('move-list'), findElement('move-count'));
  }

  listenToPlayer() {
    this.copyCodeButton.addEventListener('click', () => this.copyRoomCode());
    findElement('back-to-lobby').addEventListener('click', () => {
      this.closeRoom();
      this.onExit();
    });
  }

  startRefreshing() {
    setInterval(() => this.advanceClock(), CLOCK_REFRESH_MILLIS);
    setInterval(() => this.refreshRoom(), ROOM_REFRESH_MILLIS);
  }

  openRoom(room) {
    this.pieceSelection.clear();
    this.showRoom(room);
    this.screenNavigator.show('game');
  }

  closeRoom() {
    this.room = null;
    this.isWaitingForBot = false;
    this.promotionDialog.cancel();
  }

  showRoom(room) {
    const playerNickname = this.playerSession.player.nickname;
    this.room = room;
    this.pieceSelection.refresh(room, playerNickname);
    this.chessClock.synchronize(room);
    this.turnBoardTowards(playerNickname);
    findElement('game-code').textContent = room.code;
    findElement('white-name').textContent = room.white;
    findElement('black-name').textContent = room.black || 'Esperando rival';
    this.statusElement.textContent = describeRoomStatus(room);
    this.showTurnMessage(describeTurn(room, playerNickname), room.check);
    this.renderPosition();
  }

  /** Each player sees their own pieces at the bottom; spectators see the white ones. */
  turnBoardTowards(playerNickname) {
    const isSeenFromBlackSide = isPlayingAsBlack(this.room, playerNickname);
    this.boardView.showFromBlackSide(isSeenFromBlackSide);
    this.boardColumnElement.classList.toggle('seen-from-black', isSeenFromBlackSide);
  }

  renderPosition() {
    this.boardView.render(this.room.board, this.pieceSelection);
    this.moveListView.render(this.room.moves);
    this.clockView.render(this.chessClock, this.room);
  }

  showTurnMessage(text, isHighlighted = false) {
    this.turnMessageElement.textContent = text;
    this.turnMessageElement.classList.toggle('error', isHighlighted);
  }

  chooseSquare(squareIndex) {
    if (!this.room || !isPlayerTurn(this.room, this.playerSession.player.nickname)) return;
    const completedMove = this.pieceSelection.chooseSquare(this.room, squareIndex);
    this.boardView.render(this.room.board, this.pieceSelection);
    if (completedMove) this.playMoveWithPromotion(completedMove);
  }

  async playMoveWithPromotion(completedMove) {
    if (!isPromotionMove(this.room.board, completedMove)) {
      await this.playMove(completedMove);
      return;
    }
    const promotionPiece = await this.promotionDialog.askForPiece();
    const canStillMove = this.room && isPlayerTurn(this.room, this.playerSession.player.nickname);
    if (promotionPiece && canStillMove) await this.playMove({ ...completedMove, promotionPiece });
  }

  async playMove(completedMove) {
    const roomBeforeMove = this.room;
    if (isBotAboutToReply(roomBeforeMove)) this.showBotThinking(completedMove);
    try {
      const updatedRoom = await this.chessService.playMove(
        roomBeforeMove.code, completedMove.sourceSquareName, completedMove.targetSquareName,
        completedMove.promotionPiece);
      if (this.isRoomOpen(roomBeforeMove.code)) this.showRoom(updatedRoom);
    } catch (error) {
      if (this.isRoomOpen(roomBeforeMove.code)) this.showRejectedMove(roomBeforeMove, error);
    } finally {
      this.isWaitingForBot = false;
    }
  }

  showBotThinking(completedMove) {
    this.isWaitingForBot = true;
    this.room = createRoomAwaitingBotReply(this.room, completedMove);
    this.chessClock.restartCountdown();
    this.statusElement.textContent = 'El bot está pensando';
    this.showTurnMessage('El bot está pensando…');
    this.renderPosition();
  }

  showRejectedMove(roomBeforeMove, error) {
    if (this.isWaitingForBot) this.showRoom(roomBeforeMove);
    this.showTurnMessage(error.message, true);
  }

  advanceClock() {
    if (this.room?.status !== 'ACTIVE') return;
    this.chessClock.discountElapsedTime(this.room.turn);
    this.clockView.render(this.chessClock, this.room);
  }

  async refreshRoom() {
    if (!this.room || this.isWaitingForBot) return;
    const requestedRoomCode = this.room.code;
    try {
      const updatedRoom = await this.chessService.getRoom(requestedRoomCode);
      if (this.isRoomOpen(requestedRoomCode) && !this.isWaitingForBot) this.applyServerUpdate(updatedRoom);
    } catch (error) {
      if (error instanceof SessionExpiredError) this.onSessionExpired();
      else if (this.isRoomOpen(requestedRoomCode)) this.turnMessageElement.textContent = error.message;
    }
  }

  applyServerUpdate(updatedRoom) {
    if (hasPositionChanged(this.room, updatedRoom)) {
      this.showRoom(updatedRoom);
      return;
    }
    this.chessClock.synchronize(updatedRoom);
    this.clockView.render(this.chessClock, this.room);
  }

  isRoomOpen(roomCode) {
    return this.room?.code === roomCode;
  }

  async copyRoomCode() {
    if (!this.room) return;
    const roomCode = this.room.code;
    try {
      await navigator.clipboard.writeText(roomCode);
      this.copyCodeButton.textContent = 'Copiado';
      setTimeout(() => { this.copyCodeButton.textContent = 'Copiar código'; }, COPIED_LABEL_MILLIS);
    } catch {
      this.turnMessageElement.textContent = `Código de sala: ${roomCode}`;
    }
  }
}
