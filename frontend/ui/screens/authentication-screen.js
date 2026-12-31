import { findElement, showMessage } from '../page-elements.js';

const LOGIN_TEXTS = {
  title: 'Qué bueno verte',
  subtitle: 'Entra con tu cuenta para continuar.',
  submitLabel: 'Entrar en mi cuenta <span>→</span>',
  progressMessage: 'Comprobando tus datos…',
  passwordAutocomplete: 'current-password'
};
const REGISTRATION_TEXTS = {
  title: 'Empieza a jugar',
  subtitle: 'Crea tu cuenta en unos segundos.',
  submitLabel: 'Crear mi cuenta <span>→</span>',
  progressMessage: 'Creando cuenta…',
  passwordAutocomplete: 'new-password'
};

/** Lets players sign in or create an account with the same form. */
export class AuthenticationScreen {
  constructor({ chessService, playerSession, onAuthenticated }) {
    this.chessService = chessService;
    this.playerSession = playerSession;
    this.onAuthenticated = onAuthenticated;
    this.isRegistering = false;
    this.usernameInput = findElement('username');
    this.passwordInput = findElement('password');
    this.submitButton = findElement('auth-submit');
    this.messageElement = findElement('auth-message');
    this.listenToPlayer();
  }

  listenToPlayer() {
    findElement('login-tab').addEventListener('click', () => this.changeMode(false));
    findElement('register-tab').addEventListener('click', () => this.changeMode(true));
    findElement('auth-form').addEventListener('submit', event => {
      event.preventDefault();
      this.submitAccount();
    });
  }

  changeMode(isRegistering) {
    this.isRegistering = isRegistering;
    const modeTexts = this.currentTexts();
    findElement('register-tab').classList.toggle('selected', isRegistering);
    findElement('login-tab').classList.toggle('selected', !isRegistering);
    findElement('auth-title').textContent = modeTexts.title;
    findElement('auth-subtitle').textContent = modeTexts.subtitle;
    this.submitButton.innerHTML = modeTexts.submitLabel;
    this.passwordInput.autocomplete = modeTexts.passwordAutocomplete;
    this.passwordInput.value = '';
    showMessage(this.messageElement, '');
  }

  async submitAccount() {
    this.submitButton.disabled = true;
    showMessage(this.messageElement, this.currentTexts().progressMessage, false);
    try {
      this.playerSession.open(await this.requestSession());
      this.onAuthenticated();
    } catch (error) {
      showMessage(this.messageElement, error.message);
    } finally {
      this.submitButton.disabled = false;
    }
  }

  requestSession() {
    const username = this.usernameInput.value.trim();
    const password = this.passwordInput.value;
    return this.isRegistering
      ? this.chessService.register(username, password)
      : this.chessService.login(username, password);
  }

  currentTexts() {
    return this.isRegistering ? REGISTRATION_TEXTS : LOGIN_TEXTS;
  }
}
