package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.PlayerStatistics;

import java.io.IOException;

/** Retrieves the results of the games finished by a player. */
public interface FindPlayerStatisticsUseCase {
    PlayerStatistics findPlayerStatistics(String playerName) throws IOException;
}
