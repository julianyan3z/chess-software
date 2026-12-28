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

  createRoom(timeControl, bot) {
    return this.port.createRoom(timeControl, bot);
  }

  getRoom(code) {
    return this.port.getRoom(code);
  }

  async joinRoom(code) {
    const room = await this.port.getRoom(code);
    return room.black ? room : this.port.joinRoom(code);
  }

  listRooms() {
    return this.port.listRooms();
  }

  playMove(code, from, to) {
    return this.port.playMove(code, from, to);
  }
}
