package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.PlayerStatistics;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.in.FindPlayerStatisticsUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.util.List;

/**
 * Calculates the statistics from the stored games.
 * Counting them this way also includes games that end by timeout without any request.
 */
public final class FindPlayerStatisticsService implements FindPlayerStatisticsUseCase {
    private final RoomRepository roomRepository;
    private final PlayerStatisticsCalculator playerStatisticsCalculator = new PlayerStatisticsCalculator();

    public FindPlayerStatisticsService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public PlayerStatistics findPlayerStatistics(String playerName) throws IOException {
        List<ChessGame> storedGames = roomRepository.findAll().stream().map(StoredRoom::game).toList();
        return playerStatisticsCalculator.calculateStatistics(playerName, storedGames);
    }
}
