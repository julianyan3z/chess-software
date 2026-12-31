package software.ulpgc.chess.architecture.model;

/** Results of the games a player has finished. */
public record PlayerStatistics(int wonGames, int lostGames, int drawnGames) {
}
