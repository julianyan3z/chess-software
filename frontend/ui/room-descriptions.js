import { isPlayerTurn } from '../domain/chess-room.js';

export function describeRoomStatus(room) {
  if (room.status === 'WAITING') return 'Esperando rival';
  if (room.finishReason === 'CHECKMATE') return 'Jaque mate';
  if (room.finishReason === 'STALEMATE') return 'Tablas';
  if (room.status === 'FINISHED') return 'Partida terminada';
  return room.check ? 'Jaque' : 'En curso';
}

export function describeTurn(room, playerNickname) {
  if (room.status === 'WAITING') return 'Comparte el código para que se una tu rival.';
  if (room.finishMessage) return room.finishMessage;
  if (room.check) return `¡Jaque al rey de ${room.checkedPlayer}!`;
  if (isPlayerTurn(room, playerNickname)) return 'Te toca mover. Selecciona una pieza.';
  const currentColorName = room.turn === 'WHITE' ? 'blancas' : 'negras';
  return `Juega ${room.currentPlayer || 'tu rival'} (${currentColorName}).`;
}
