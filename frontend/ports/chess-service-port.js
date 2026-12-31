/** Contract used by the frontend application to talk to a chess server. */
export class ChessServicePort {
  async register(username, password) { throw new Error('register is not implemented'); }
  async login(username, password) { throw new Error('login is not implemented'); }
  async getCurrentPlayer() { throw new Error('getCurrentPlayer is not implemented'); }
  async getPlayerStatistics() { throw new Error('getPlayerStatistics is not implemented'); }
  async createRoom(timeControl, bot) { throw new Error('createRoom is not implemented'); }
  async getRoom(code) { throw new Error('getRoom is not implemented'); }
  async joinRoom(code) { throw new Error('joinRoom is not implemented'); }
  async listRooms() { throw new Error('listRooms is not implemented'); }
  async playMove(code, from, to, promotion) { throw new Error('playMove is not implemented'); }
}
