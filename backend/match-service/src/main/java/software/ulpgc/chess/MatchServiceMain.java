package software.ulpgc.chess;

import software.ulpgc.chess.infrastructure.adapters.in.http.ChessHttpServer;
import software.ulpgc.chess.infrastructure.configuration.ChessHttpServerFactory;
import software.ulpgc.chess.infrastructure.configuration.ServerConfiguration;

import java.io.IOException;

/** Starts the chess backend. */
public final class MatchServiceMain {
    public static void main(String[] commandLineArguments) throws IOException {
        ServerConfiguration configuration = ServerConfiguration.fromEnvironment(System.getenv());
        ChessHttpServer chessHttpServer = new ChessHttpServerFactory().createServer(configuration);
        Runtime.getRuntime().addShutdownHook(new Thread(chessHttpServer::stop));
        chessHttpServer.start();
        System.out.println("Chess backend listo en http://localhost:" + configuration.port()
                + " (base SQLite: " + configuration.matchDatabaseFile().toAbsolutePath() + ")");
    }
}
