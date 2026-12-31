package software.ulpgc.chess;

import software.ulpgc.chess.infrastructure.adapters.in.http.ChessHttpServer;
import software.ulpgc.chess.infrastructure.adapters.out.SqliteRoomRepository;
import software.ulpgc.chess.infrastructure.adapters.out.SqliteIdentityRepository;
import software.ulpgc.chess.infrastructure.adapters.out.security.Pbkdf2PasswordHasher;
import software.ulpgc.chess.infrastructure.adapters.out.security.SecureRandomSessionTokenGenerator;
import software.ulpgc.chess.infrastructure.dialect.SqliteDialect;
import software.ulpgc.chess.architecture.usecases.RoomService;
import software.ulpgc.chess.architecture.usecases.AccountService;
import java.nio.file.Path;

/** Starts the match service and connects its adapters to the room service. */
public final class MatchServiceMain {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("chess.port",
                System.getenv().getOrDefault("CHESS_PORT", "8080")));
        String databaseFile = System.getProperty("chess.database",
                System.getenv().getOrDefault("CHESS_DB_PATH", "data/match.db"));

        String authFile=System.getenv().getOrDefault("CHESS_AUTH_DB_PATH", "data/auth.db");
        String playerFile=System.getenv().getOrDefault("CHESS_PLAYER_DB_PATH", "data/player.db");
        SqliteDialect sqliteDialect=new SqliteDialect();
        SqliteIdentityRepository identities=new SqliteIdentityRepository(Path.of(authFile),Path.of(playerFile),sqliteDialect);
        RoomService roomService = new RoomService(new SqliteRoomRepository(Path.of(databaseFile),sqliteDialect));
        ChessHttpServer server = new ChessHttpServer(port, roomService,new AccountService(identities, identities,
                new Pbkdf2PasswordHasher(), new SecureRandomSessionTokenGenerator()));
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        server.start();
        System.out.println("Chess backend listo en http://localhost:" + port
                + " (base SQLite: " + Path.of(databaseFile).toAbsolutePath() + ")");
    }
}
