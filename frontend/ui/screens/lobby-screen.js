import { SessionExpiredError } from '../../ports/session-expired-error.js';
import { findElement, showMessage } from '../page-elements.js';
import { PlayerStatisticsView } from '../player-statistics-view.js';
import { RoomListView } from '../room-list-view.js';

const ROOM_LIST_REFRESH_MILLIS = 7000;

/** Lets players create, join and browse rooms. */
export class LobbyScreen {
  constructor({ chessService, playerSession, screenNavigator, onRoomOpened, onSessionExpired }) {
    this.chessService = chessService;
    this.playerSession = playerSession;
    this.screenNavigator = screenNavigator;
    this.onRoomOpened = onRoomOpened;
    this.onSessionExpired = onSessionExpired;
    this.roomCodeInput = findElement('room-code');
    this.timeControlSelect = findElement('time-control');
    this.messageElement = findElement('lobby-message');
    this.createRoomButton = findElement('create-room');
    this.createBotGameButton = findElement('create-bot');
    this.joinRoomButton = findElement('join-room');
    this.roomListView = new RoomListView(findElement('rooms-list'), roomCode => this.joinListedRoom(roomCode));
    this.playerStatisticsView = new PlayerStatisticsView(
      findElement('won-games'), findElement('lost-games'), findElement('drawn-games'));
    this.listenToPlayer();
  }

  listenToPlayer() {
    this.createRoomButton.addEventListener('click', () => this.createRoom(false));
    this.createBotGameButton.addEventListener('click', () => this.createRoom(true));
    this.joinRoomButton.addEventListener('click', () => this.joinRoom());
    this.roomCodeInput.addEventListener('keydown', event => {
      if (event.key === 'Enter') this.joinRoom();
    });
    findElement('refresh-rooms').addEventListener('click', () => this.refreshRooms());
    setInterval(() => this.refreshRooms(), ROOM_LIST_REFRESH_MILLIS);
  }

  show() {
    findElement('account-name').textContent = this.playerSession.player.username;
    findElement('welcome-name').textContent = this.playerSession.player.nickname;
    this.screenNavigator.show('lobby');
    this.refreshRooms();
    this.refreshStatistics();
  }

  createRoom(isBotGame) {
    const timeControlMinutes = Number(this.timeControlSelect.value);
    return this.openRoom(() => this.chessService.createRoom(timeControlMinutes, isBotGame));
  }

  joinListedRoom(roomCode) {
    this.roomCodeInput.value = roomCode;
    this.joinRoom();
  }

  async joinRoom() {
    const roomCode = this.roomCodeInput.value.trim().toUpperCase();
    if (!roomCode) {
      showMessage(this.messageElement, 'Escribe el código de la sala.');
      return;
    }
    await this.openRoom(() => this.chessService.joinRoom(roomCode, this.playerSession.player.nickname));
  }

  async openRoom(requestRoom) {
    this.setButtonsDisabled(true);
    try {
      const room = await requestRoom();
      showMessage(this.messageElement, '');
      this.onRoomOpened(room);
    } catch (error) {
      showMessage(this.messageElement, error.message);
    } finally {
      this.setButtonsDisabled(false);
    }
  }

  async refreshRooms() {
    if (!this.screenNavigator.isShowing('lobby')) return;
    try {
      const rooms = await this.chessService.listRooms();
      if (!this.screenNavigator.isShowing('lobby')) return;
      this.roomListView.render(rooms, this.playerSession.player.nickname);
    } catch (error) {
      this.handleRefreshError(error);
    }
  }

  async refreshStatistics() {
    try {
      this.playerStatisticsView.render(await this.chessService.getPlayerStatistics());
    } catch (error) {
      this.handleRefreshError(error);
    }
  }

  handleRefreshError(error) {
    if (error instanceof SessionExpiredError) this.onSessionExpired();
    else showMessage(this.messageElement, error.message);
  }

  setButtonsDisabled(areDisabled) {
    for (const button of [this.createRoomButton, this.createBotGameButton, this.joinRoomButton]) {
      button.disabled = areDisabled;
    }
  }
}
