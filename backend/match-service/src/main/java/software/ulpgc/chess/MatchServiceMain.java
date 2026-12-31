package software.ulpgc.chess;

import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.architecture.ports.in.RoomUseCases;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.PlayerProfileRepository;
import software.ulpgc.chess.architecture.ports.out.PlayerSessionRepository;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;
import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;
import software.ulpgc.chess.architecture.ports.out.UserAccountRepository;
import software.ulpgc.chess.architecture.usecases.account.AuthenticatePlayerService;
import software.ulpgc.chess.architecture.usecases.account.LoginPlayerService;
import software.ulpgc.chess.architecture.usecases.account.PlayerSessionCreator;
import software.ulpgc.chess.architecture.usecases.account.RegisterPlayerService;
import software.ulpgc.chess.architecture.usecases.room.BotTurnPlayer;
import software.ulpgc.chess.architecture.usecases.room.CreateRoomService;
import software.ulpgc.chess.architecture.usecases.room.FindMatchByIdService;
import software.ulpgc.chess.architecture.usecases.room.FindRoomByCodeService;
import software.ulpgc.chess.architecture.usecases.room.JoinRoomService;
import software.ulpgc.chess.architecture.usecases.room.ListRoomsService;
import software.ulpgc.chess.architecture.usecases.room.PlayMoveService;
import software.ulpgc.chess.infrastructure.adapters.in.http.ChessHttpServer;
import software.ulpgc.chess.infrastructure.adapters.in.http.RequestPlayerAuthenticator;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.AccountController;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.HealthController;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.HttpController;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.MatchController;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.RoomController;
import software.ulpgc.chess.infrastructure.adapters.out.security.Pbkdf2PasswordHasher;
import software.ulpgc.chess.infrastructure.adapters.out.security.SecureRandomSessionTokenGenerator;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqliteConnectionFactory;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqlitePlayerProfileRepository;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqlitePlayerSessionRepository;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqliteRoomRepository;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqliteUserAccountRepository;
import software.ulpgc.chess.infrastructure.adapters.out.timing.FixedBotThinkingDelay;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/** Starts the match service and connects the adapters to the use cases. */
public final class MatchServiceMain {
    private static final Duration BOT_THINKING_TIME = Duration.ofMillis(350);

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getProperty("chess.port", readSetting("CHESS_PORT", "8080")));
        Path matchDatabaseFile = Path.of(System.getProperty("chess.database",
                readSetting("CHESS_DB_PATH", "data/match.db")));
        Path authDatabaseFile = Path.of(readSetting("CHESS_AUTH_DB_PATH", "data/auth.db"));
        Path playerDatabaseFile = Path.of(readSetting("CHESS_PLAYER_DB_PATH", "data/player.db"));

        AccountUseCases accountUseCases = createAccountUseCases(
                new SqliteConnectionFactory(authDatabaseFile), new SqliteConnectionFactory(playerDatabaseFile));
        RoomUseCases roomUseCases = createRoomUseCases(
                new SqliteRoomRepository(new SqliteConnectionFactory(matchDatabaseFile)));

        ChessHttpServer chessHttpServer = new ChessHttpServer(port,
                createControllers(roomUseCases, accountUseCases));
        Runtime.getRuntime().addShutdownHook(new Thread(chessHttpServer::stop));
        chessHttpServer.start();
        System.out.println("Chess backend listo en http://localhost:" + port
                + " (base SQLite: " + matchDatabaseFile.toAbsolutePath() + ")");
    }

    private static List<HttpController> createControllers(RoomUseCases roomUseCases,
                                                          AccountUseCases accountUseCases) {
        RequestPlayerAuthenticator requestPlayerAuthenticator =
                new RequestPlayerAuthenticator(accountUseCases.authenticatePlayer());
        return List.of(
                new HealthController(readSetting("HOSTNAME", "local")),
                new AccountController(accountUseCases, requestPlayerAuthenticator),
                new RoomController(roomUseCases, requestPlayerAuthenticator),
                new MatchController(roomUseCases, requestPlayerAuthenticator));
    }

    private static AccountUseCases createAccountUseCases(SqliteConnectionFactory authDatabase,
                                                         SqliteConnectionFactory playerDatabase) throws IOException {
        UserAccountRepository userAccountRepository = new SqliteUserAccountRepository(authDatabase);
        PlayerSessionRepository playerSessionRepository = new SqlitePlayerSessionRepository(authDatabase);
        PlayerProfileRepository playerProfileRepository = new SqlitePlayerProfileRepository(playerDatabase);
        PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();
        SessionTokenGenerator sessionTokenGenerator = new SecureRandomSessionTokenGenerator();
        PlayerSessionCreator playerSessionCreator =
                new PlayerSessionCreator(playerSessionRepository, sessionTokenGenerator);
        return new AccountUseCases(
                new RegisterPlayerService(
                        userAccountRepository, playerProfileRepository, passwordHasher, playerSessionCreator),
                new LoginPlayerService(
                        userAccountRepository, playerProfileRepository, passwordHasher, playerSessionCreator),
                new AuthenticatePlayerService(playerSessionRepository, userAccountRepository,
                        playerProfileRepository, sessionTokenGenerator));
    }

    private static RoomUseCases createRoomUseCases(RoomRepository roomRepository) {
        BotTurnPlayer botTurnPlayer = new BotTurnPlayer(new FixedBotThinkingDelay(BOT_THINKING_TIME));
        return new RoomUseCases(
                new CreateRoomService(roomRepository),
                new JoinRoomService(roomRepository),
                new PlayMoveService(roomRepository, botTurnPlayer),
                new FindRoomByCodeService(roomRepository),
                new FindMatchByIdService(roomRepository),
                new ListRoomsService(roomRepository));
    }

    private static String readSetting(String environmentVariableName, String defaultValue) {
        return System.getenv().getOrDefault(environmentVariableName, defaultValue);
    }
}
