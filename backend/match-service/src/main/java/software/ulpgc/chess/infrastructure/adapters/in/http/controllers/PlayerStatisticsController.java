package software.ulpgc.chess.infrastructure.adapters.in.http.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.PlayerStatistics;
import software.ulpgc.chess.architecture.ports.in.FindPlayerStatisticsUseCase;
import software.ulpgc.chess.infrastructure.adapters.in.http.RequestPlayerAuthenticator;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonResponseWriter;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.PlayerStatisticsJsonSerializer;

import java.io.IOException;

/** Shows the results of the current player. */
public final class PlayerStatisticsController implements HttpController {
    private final FindPlayerStatisticsUseCase findPlayerStatisticsUseCase;
    private final RequestPlayerAuthenticator requestPlayerAuthenticator;
    private final PlayerStatisticsJsonSerializer playerStatisticsJsonSerializer = new PlayerStatisticsJsonSerializer();
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter();

    public PlayerStatisticsController(FindPlayerStatisticsUseCase findPlayerStatisticsUseCase,
                                      RequestPlayerAuthenticator requestPlayerAuthenticator) {
        this.findPlayerStatisticsUseCase = findPlayerStatisticsUseCase;
        this.requestPlayerAuthenticator = requestPlayerAuthenticator;
    }

    @Override
    public void registerRoutes(Javalin server) {
        server.get("/api/me/statistics", this::showCurrentPlayerStatistics);
    }

    private void showCurrentPlayerStatistics(Context requestContext) throws IOException {
        AuthenticatedPlayer currentPlayer = requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        PlayerStatistics playerStatistics =
                findPlayerStatisticsUseCase.findPlayerStatistics(currentPlayer.nickname());
        jsonResponseWriter.writeResponse(requestContext, HttpStatus.OK,
                playerStatisticsJsonSerializer.serializeStatistics(playerStatistics));
    }
}
