import { BrowserSessionTokenStorage } from './adapters/browser-session-token-storage.js';
import { HttpChessService } from './adapters/http-chess-service.js';
import { ChessService } from './application/chess-service.js';
import { PlayerSession } from './application/player-session.js';
import { ChessRoomsInterface } from './ui/chess-rooms-interface.js';

const playerSession = new PlayerSession(new BrowserSessionTokenStorage());
const chessService = new ChessService(new HttpChessService(() => playerSession.token));

new ChessRoomsInterface(chessService, playerSession).start();
