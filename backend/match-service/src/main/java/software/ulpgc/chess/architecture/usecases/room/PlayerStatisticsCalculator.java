package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.PlayerStatistics;

import java.util.List;

/** Counts the wins, losses and draws of a player. */
final class PlayerStatisticsCalculator {
    private static final String FINISHED_STATUS = "FINISHED";

    PlayerStatistics calculateStatistics(String playerName, List<ChessGame> games) {
        int wonGames = 0;
        int lostGames = 0;
        int drawnGames = 0;
        for (ChessGame game : games) {
            if (!isFinishedGameOf(playerName, game)) {
                continue;
            }
            String winnerName = game.winner();
            if (winnerName == null) {
                drawnGames++;
            } else if (winnerName.equalsIgnoreCase(playerName)) {
                wonGames++;
            } else {
                lostGames++;
            }
        }
        return new PlayerStatistics(wonGames, lostGames, drawnGames);
    }

    private static boolean isFinishedGameOf(String playerName, ChessGame game) {
        boolean isPlayerInGame = playerName.equalsIgnoreCase(game.white()) || playerName.equalsIgnoreCase(game.black());
        return isPlayerInGame && FINISHED_STATUS.equals(game.status());
    }
}
