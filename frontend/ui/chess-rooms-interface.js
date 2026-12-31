import { findElement } from './page-elements.js';
import { AuthenticationScreen } from './screens/authentication-screen.js';
import { GameScreen } from './screens/game-screen.js';
import { LobbyScreen } from './screens/lobby-screen.js';
import { ScreenNavigator } from './screens/screen-navigator.js';

/** Connects the screens and decides which one follows each player action. */
export class ChessRoomsInterface {
  constructor(chessService, playerSession) {
    this.chessService = chessService;
    this.playerSession = playerSession;
    this.screenNavigator = new ScreenNavigator();
    const sharedDependencies = { chessService, playerSession, screenNavigator: this.screenNavigator };
    this.authenticationScreen = new AuthenticationScreen({
      ...sharedDependencies,
      onAuthenticated: () => this.lobbyScreen.show()
    });
    this.lobbyScreen = new LobbyScreen({
      ...sharedDependencies,
      onRoomOpened: room => this.gameScreen.openRoom(room),
      onSessionExpired: () => this.logout()
    });
    this.gameScreen = new GameScreen({
      ...sharedDependencies,
      onExit: () => this.lobbyScreen.show(),
      onSessionExpired: () => this.logout()
    });
    findElement('logout').addEventListener('click', () => this.logout());
  }

  async start() {
    if (!this.playerSession.hasToken()) {
      this.screenNavigator.show('authentication');
      return;
    }
    try {
      this.playerSession.resumeAs(await this.chessService.getCurrentPlayer());
      this.lobbyScreen.show();
    } catch {
      this.logout();
    }
  }

  logout() {
    this.gameScreen.closeRoom();
    this.playerSession.close();
    this.screenNavigator.show('authentication');
  }
}
