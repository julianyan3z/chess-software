/** Shows how many games the player has won, lost and drawn. */
export class PlayerStatisticsView {
  constructor(wonGamesElement, lostGamesElement, drawnGamesElement) {
    this.wonGamesElement = wonGamesElement;
    this.lostGamesElement = lostGamesElement;
    this.drawnGamesElement = drawnGamesElement;
  }

  render(playerStatistics) {
    this.wonGamesElement.textContent = playerStatistics.wonGames;
    this.lostGamesElement.textContent = playerStatistics.lostGames;
    this.drawnGamesElement.textContent = playerStatistics.drawnGames;
  }
}
