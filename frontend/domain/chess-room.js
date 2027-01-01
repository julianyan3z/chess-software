import { toSquareIndex } from './board-square.js';

export function isRoomPlayer(room, playerNickname) {
  return isSameNickname(room.white, playerNickname) || isSameNickname(room.black, playerNickname);
}

export function isPlayingAsBlack(room, playerNickname) {
  return isSameNickname(room.black, playerNickname);
}

export function isPlayerTurn(room, playerNickname) {
  return room.status === 'ACTIVE' && isSameNickname(room.currentPlayer, playerNickname);
}

export function isPieceOfCurrentTurn(room, piece) {
  const currentColor = room.turn === 'WHITE' ? 'w' : 'b';
  return Boolean(piece) && piece[0] === currentColor;
}

export function isBotAboutToReply(room) {
  return room.botGame && room.turn === 'WHITE';
}

export function hasPositionChanged(previousRoom, updatedRoom) {
  return updatedRoom.moves.length !== previousRoom.moves.length
    || updatedRoom.status !== previousRoom.status
    || updatedRoom.turn !== previousRoom.turn;
}

/** Anticipates White's move so it is visible while the bot prepares its reply. */
export function createRoomAwaitingBotReply(room, { sourceSquareName, targetSquareName, promotionPiece }) {
  const board = room.board.slice();
  const movingPiece = board[toSquareIndex(sourceSquareName)];
  board[toSquareIndex(targetSquareName)] = promotionPiece ? `${movingPiece[0]}${promotionPiece}` : movingPiece;
  board[toSquareIndex(sourceSquareName)] = '';
  return {
    ...room,
    board,
    moves: [...room.moves, `${sourceSquareName}${targetSquareName}${promotionPiece?.toLowerCase() ?? ''}`],
    turn: 'BLACK',
    currentPlayer: room.black
  };
}

function isSameNickname(firstNickname, secondNickname) {
  return Boolean(firstNickname) && firstNickname.toLowerCase() === secondNickname.toLowerCase();
}
