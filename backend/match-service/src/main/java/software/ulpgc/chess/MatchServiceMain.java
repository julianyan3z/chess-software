package software.ulpgc.chess;

import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;
import software.ulpgc.chess.architecture.usecases.RoomService;
import software.ulpgc.chess.architecture.usecases.account.AuthenticatePlayerService;
import software.ulpgc.chess.architecture.usecases.account.LoginPlayerService;
import software.ulpgc.chess.architecture.usecases.account.PlayerSessionCreator;
import software.ulpgc.chess.architecture.usecases.account.RegisterPlayerService;
import software.ulpgc.chess.infrastructure.adapters.in.http.ChessHttpServer;
import software.ulpgc.chess.infrastructure.adapters.out.SqliteIdentityRepository;
import software.ulpgc.chess.infrastructure.adapters.out.SqliteRoomRepository;
import software.ulpgc.chess.infrastructure.adapters.out.security.Pbkdf2PasswordHasher;
import software.ulpgc.chess.infrastructure.adapters.out.security.SecureRandomSessionTokenGenerator;
import software.ulpgc.chess.infrastructure.dialect.SqliteDialect;

import java.io.IOException;
import java.nio.file.Path;

/** Starts the match service and connects the adapters to the use cases. */
public final class MatchServiceMain {
    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getProperty("chess.port", readSetting("CHESS_PORT", "8080")));
        Path matchDatabaseFile = Path.of(System.getProperty("chess.database",
                readSetting("CHESS_DB_PATH", "data/match.db")));
        Path authDatabaseFile = Path.of(readSetting("CHESS_AUTH_DB_PATH", "data/auth.db"));
        Path playerDatabaseFile = Path.of(readSetting("CHESS_PLAYER_DB_PATH", "data/player.db"));

        SqliteDialect sqliteDialect = new SqliteDialect();
        AccountUseCases accountUseCases = createAccountUseCases(
                new SqliteIdentityRepository(authDatabaseFile, playerDatabaseFile, sqliteDialect));
        RoomService roomService = new RoomService(new SqliteRoomRepository(matchDatabaseFile, sqliteDialect));

        ChessHttpServer chessHttpServer = new ChessHttpServer(port, roomService, accountUseCases);
        Runtime.getRuntime().addShutdownHook(new Thread(chessHttpServer::stop));
        chessHttpServer.start();
        System.out.println("Chess backend listo en http://localhost:" + port
                + " (base SQLite: " + matchDatabaseFile.toAbsolutePath() + ")");
    }

    private static AccountUseCases createAccountUseCases(SqliteIdentityRepository identityRepository) {
        PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();
        SessionTokenGenerator sessionTokenGenerator = new SecureRandomSessionTokenGenerator();
        PlayerSessionCreator playerSessionCreator =
                new PlayerSessionCreator(identityRepository, sessionTokenGenerator);
        return new AccountUseCases(
                new RegisterPlayerService(
                        identityRepository, identityRepository, passwordHasher, playerSessionCreator),
                new LoginPlayerService(
                        identityRepository, identityRepository, passwordHasher, playerSessionCreator),
                new AuthenticatePlayerService(identityRepository, identityRepository, sessionTokenGenerator));
    }

    private static String readSetting(String environmentVariableName, String defaultValue) {
        return System.getenv().getOrDefault(environmentVariableName, defaultValue);
    }
}
