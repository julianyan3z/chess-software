/** Frontend use cases; depends on the chess service port, not HTTP. */
export class ChessService {
  constructor(port) {
    this.port = port;
  }

  register(username, password) {
    return this.port.register(username, password);
  }

  login(username, password) {
    return this.port.login(username, password);
  }

  getCurrentPlayer() {
    return this.port.getCurrentPlayer();
  }

  getPlayerStatistics() {
    return this.port.getPlayerStatistics();
  }

  createRoom(timeControl, bot) {
    return this.port.createRoom(timeControl, bot);
  }

  getRoom(code) {
    return this.port.getRoom(code);
  }

  /** Opens a room, taking the free seat only when the player is not its creator. */
  async joinRoom(roomCode, playerNickname) {
    const room = await this.port.getRoom(roomCode);
    const hasTwoPlayers = Boolean(room.black);
    const isRoomCreator = room.white.toLowerCase() === playerNickname.toLowerCase();
    return hasTwoPlayers || isRoomCreator ? room : this.port.joinRoom(roomCode);
  }

  listRooms() {
    return this.port.listRooms();
  }

  playMove(code, from, to, promotion) {
    return this.port.playMove(code, from, to, promotion);
  }
}
