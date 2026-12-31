const SECONDS_PER_MINUTE = 60;

/** Shows the remaining time of both players and highlights the running clock. */
export class ClockView {
  constructor(whiteClockElement, blackClockElement) {
    this.whiteClockElement = whiteClockElement;
    this.blackClockElement = blackClockElement;
  }

  render(chessClock, room) {
    this.whiteClockElement.textContent = formatRemainingTime(chessClock.whiteMillis);
    this.blackClockElement.textContent = formatRemainingTime(chessClock.blackMillis);
    const isGameActive = room.status === 'ACTIVE';
    this.whiteClockElement.classList.toggle('active', isGameActive && room.turn === 'WHITE');
    this.blackClockElement.classList.toggle('active', isGameActive && room.turn === 'BLACK');
  }
}

export function formatRemainingTime(remainingMillis) {
  const totalSeconds = Math.max(0, Math.floor(remainingMillis / 1000));
  const minutes = Math.floor(totalSeconds / SECONDS_PER_MINUTE);
  return `${padWithZero(minutes)}:${padWithZero(totalSeconds % SECONDS_PER_MINUTE)}`;
}

function padWithZero(number) {
  return String(number).padStart(2, '0');
}
