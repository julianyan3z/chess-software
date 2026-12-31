import { createHttpApi } from './http-api.js';
import { ChessServicePort } from '../ports/chess-service-port.js';

/** Connects chess service operations to the backend's HTTP routes. */
export class HttpChessService extends ChessServicePort {
  constructor(getToken) {
    super();
    this.api = createHttpApi(getToken);
  }

  register(username, password) {
    return this.api.post('/register', { username, password });
  }

  login(username, password) {
    return this.api.post('/login', { username, password });
  }

  getCurrentPlayer() {
    return this.api.get('/me');
  }

  getPlayerStatistics() {
    return this.api.get('/me/statistics');
  }

  createRoom(timeControl, bot) {
    return this.api.post('/rooms', { timeControl, bot });
  }

  getRoom(code) {
    return this.api.get(`/rooms/${encodeURIComponent(code)}`);
  }

  joinRoom(code) {
    return this.api.post(`/rooms/${encodeURIComponent(code)}/join`);
  }

  listRooms() {
    return this.api.get('/rooms');
  }

  playMove(code, from, to, promotion) {
    return this.api.post(`/rooms/${encodeURIComponent(code)}/moves`, { from, to, promotion });
  }
}
