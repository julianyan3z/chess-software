/** Counts down the time of the player whose turn it is between server updates. */
export class ChessClock {
  constructor(readCurrentMillis = Date.now) {
    this.readCurrentMillis = readCurrentMillis;
    this.whiteMillis = 0;
    this.blackMillis = 0;
    this.restartCountdown();
  }

  synchronize(room) {
    this.whiteMillis = room.whiteTimeMillis;
    this.blackMillis = room.blackTimeMillis;
    this.restartCountdown();
  }

  restartCountdown() {
    this.lastUpdateMillis = this.readCurrentMillis();
  }

  discountElapsedTime(currentTurn) {
    const elapsedMillis = this.readCurrentMillis() - this.lastUpdateMillis;
    this.restartCountdown();
    if (currentTurn === 'WHITE') this.whiteMillis = Math.max(0, this.whiteMillis - elapsedMillis);
    else this.blackMillis = Math.max(0, this.blackMillis - elapsedMillis);
  }
}
