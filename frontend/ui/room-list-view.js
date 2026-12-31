import { isRoomPlayer } from '../domain/chess-room.js';
import { createElement } from './page-elements.js';

/** Shows the available rooms and reports which one the player wants to open. */
export class RoomListView {
  constructor(roomListElement, onRoomChosen) {
    this.roomListElement = roomListElement;
    this.onRoomChosen = onRoomChosen;
  }

  render(rooms, playerNickname) {
    const roomRows = rooms.length
      ? rooms.map(room => this.createRoomRow(room, playerNickname))
      : [createElement('div', 'empty-state', 'Todavía no hay salas. ¡Crea la primera!')];
    this.roomListElement.replaceChildren(...roomRows);
  }

  createRoomRow(room, playerNickname) {
    const roomInformation = createElement('div', 'room-meta');
    roomInformation.append(
      createElement('strong', '', room.code),
      createElement('span', '', describeRoomPlayers(room)));
    const openRoomButton = createElement('button', 'button button-secondary',
      describeRoomAction(room, playerNickname));
    openRoomButton.addEventListener('click', () => this.onRoomChosen(room.code));
    const roomRow = createElement('div', 'room-row');
    roomRow.append(roomInformation, openRoomButton);
    return roomRow;
  }
}

function describeRoomPlayers(room) {
  const rivalDescription = room.black ? ` vs ${room.black}` : ' · esperando rival';
  return `${room.white}${rivalDescription} · ${room.timeControlMinutes} min`;
}

export function describeRoomAction(room, playerNickname) {
  if (room.status !== 'FINISHED' && isRoomPlayer(room, playerNickname)) return 'Volver';
  return room.status === 'WAITING' ? 'Unirse' : 'Ver';
}
