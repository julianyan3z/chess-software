package software.ulpgc.chess.infrastructure.adapters.in.http.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.architecture.ports.in.RoomUseCases;
import software.ulpgc.chess.infrastructure.adapters.in.http.RequestPlayerAuthenticator;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.ChessGameJsonSerializer;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonResponseWriter;

import java.io.IOException;

/** Handles queries over the registered games. */
public final class MatchController implements HttpController {
    private static final String MATCH_ID_PARAMETER = "id";
    private final RoomUseCases roomUseCases;
    private final RequestPlayerAuthenticator requestPlayerAuthenticator;
    private final ChessGameJsonSerializer chessGameJsonSerializer = new ChessGameJsonSerializer();
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter();

    public MatchController(RoomUseCases roomUseCases, RequestPlayerAuthenticator requestPlayerAuthenticator) {
        this.roomUseCases = roomUseCases;
        this.requestPlayerAuthenticator = requestPlayerAuthenticator;
    }

    @Override
    public void registerRoutes(Javalin server) {
        server.get("/api/matches", this::listMatches);
        server.get("/api/matches/{id}", this::showMatch);
    }

    private void listMatches(Context requestContext) throws IOException {
        requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        jsonResponseWriter.writeResponse(requestContext, HttpStatus.OK,
                chessGameJsonSerializer.serializeGames(roomUseCases.listRooms().listRooms()));
    }

    private void showMatch(Context requestContext) throws IOException {
        requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        jsonResponseWriter.writeResponse(requestContext, HttpStatus.OK, chessGameJsonSerializer.serializeGame(
                roomUseCases.findMatchById().findMatchById(requestContext.pathParam(MATCH_ID_PARAMETER))));
    }
}
