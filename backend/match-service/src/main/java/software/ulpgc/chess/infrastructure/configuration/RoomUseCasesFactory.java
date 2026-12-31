package software.ulpgc.chess.infrastructure.configuration;

import software.ulpgc.chess.architecture.ports.in.RoomUseCases;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.architecture.usecases.room.BotTurnPlayer;
import software.ulpgc.chess.architecture.usecases.room.CreateRoomService;
import software.ulpgc.chess.architecture.usecases.room.FindMatchByIdService;
import software.ulpgc.chess.architecture.usecases.room.FindPlayerStatisticsService;
import software.ulpgc.chess.architecture.usecases.room.FindRoomByCodeService;
import software.ulpgc.chess.architecture.usecases.room.JoinRoomService;
import software.ulpgc.chess.architecture.usecases.room.ListRoomsService;
import software.ulpgc.chess.architecture.usecases.room.PlayMoveService;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqliteConnectionFactory;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqliteRoomRepository;
import software.ulpgc.chess.infrastructure.adapters.out.timing.FixedBotThinkingDelay;

import java.io.IOException;
import java.time.Duration;

/** Connects the room use cases with their SQLite and timing adapters. */
final class RoomUseCasesFactory {
    private static final Duration BOT_THINKING_TIME = Duration.ofMillis(350);

    RoomUseCases createRoomUseCases(ServerConfiguration configuration) throws IOException {
        RoomRepository roomRepository =
                new SqliteRoomRepository(new SqliteConnectionFactory(configuration.matchDatabaseFile()));
        BotTurnPlayer botTurnPlayer = new BotTurnPlayer(new FixedBotThinkingDelay(BOT_THINKING_TIME));

        return new RoomUseCases(
                new CreateRoomService(roomRepository),
                new JoinRoomService(roomRepository),
                new PlayMoveService(roomRepository, botTurnPlayer),
                new FindRoomByCodeService(roomRepository),
                new FindMatchByIdService(roomRepository),
                new ListRoomsService(roomRepository),
                new FindPlayerStatisticsService(roomRepository));
    }
}
