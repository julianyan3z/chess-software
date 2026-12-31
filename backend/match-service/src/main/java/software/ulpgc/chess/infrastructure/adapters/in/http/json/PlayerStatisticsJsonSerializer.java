package software.ulpgc.chess.infrastructure.adapters.in.http.json;

import software.ulpgc.chess.architecture.model.PlayerStatistics;

/** Converts player statistics to JSON. */
public final class PlayerStatisticsJsonSerializer {
    public String serializeStatistics(PlayerStatistics playerStatistics) {
        return new JsonObjectBuilder()
                .addNumber("wonGames", playerStatistics.wonGames())
                .addNumber("lostGames", playerStatistics.lostGames())
                .addNumber("drawnGames", playerStatistics.drawnGames())
                .build();
    }
}
