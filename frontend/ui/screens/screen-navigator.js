import { findElement } from '../page-elements.js';

/** Shows one screen at a time. The account bar is only visible after signing in. */
export class ScreenNavigator {
  constructor() {
    this.screenElementsByName = {
      authentication: findElement('auth-screen'),
      lobby: findElement('lobby-screen'),
      game: findElement('game-screen')
    };
    this.accountBarElement = findElement('account-bar');
  }

  show(screenName) {
    for (const [name, screenElement] of Object.entries(this.screenElementsByName)) {
      screenElement.hidden = name !== screenName;
    }
    this.accountBarElement.hidden = screenName === 'authentication';
  }

  isShowing(screenName) {
    return !this.screenElementsByName[screenName].hidden;
  }
}
