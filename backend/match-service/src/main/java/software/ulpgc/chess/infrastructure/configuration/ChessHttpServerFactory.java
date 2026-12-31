package software.ulpgc.chess.infrastructure.configuration;

import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.architecture.ports.in.RoomUseCases;
import software.ulpgc.chess.infrastructure.adapters.in.http.ChessHttpServer;
import software.ulpgc.chess.infrastructure.adapters.in.http.RequestPlayerAuthenticator;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.AccountController;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.HealthController;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.MatchController;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.PlayerStatisticsController;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.RoomController;

import java.io.IOException;
import java.util.List;

/** Assembles the HTTP server with its controllers and use cases. */
public final class ChessHttpServerFactory {
    public ChessHttpServer createServer(ServerConfiguration configuration) throws IOException {
        AccountUseCases accountUseCases = new AccountUseCasesFactory().createAccountUseCases(configuration);
        RoomUseCases roomUseCases = new RoomUseCasesFactory().createRoomUseCases(configuration);
        RequestPlayerAuthenticator requestPlayerAuthenticator =
                new RequestPlayerAuthenticator(accountUseCases.authenticatePlayer());

        return new ChessHttpServer(configuration.port(), List.of(
                new HealthController(configuration.backendInstanceName()),
                new AccountController(accountUseCases, requestPlayerAuthenticator),
                new PlayerStatisticsController(roomUseCases.findPlayerStatistics(), requestPlayerAuthenticator),
                new RoomController(roomUseCases, requestPlayerAuthenticator),
                new MatchController(roomUseCases, requestPlayerAuthenticator)));
    }
}
