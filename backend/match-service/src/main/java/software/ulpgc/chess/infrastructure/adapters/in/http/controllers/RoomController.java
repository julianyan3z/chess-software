package software.ulpgc.chess.infrastructure.adapters.in.http.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.domain.PromotionPiece;
import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.ports.in.RoomUseCases;
import software.ulpgc.chess.infrastructure.adapters.in.http.RequestPlayerAuthenticator;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.ChessGameJsonSerializer;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonRequestReader;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonResponseWriter;

import java.io.IOException;

/** Handles room creation, access and moves. */
public final class RoomController implements HttpController {
    private static final String ROOM_CODE_PARAMETER = "code";
    private static final int DEFAULT_TIME_CONTROL_MINUTES = 10;
    private final RoomUseCases roomUseCases;
    private final RequestPlayerAuthenticator requestPlayerAuthenticator;
    private final ChessGameJsonSerializer chessGameJsonSerializer = new ChessGameJsonSerializer();
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter();

    public RoomController(RoomUseCases roomUseCases, RequestPlayerAuthenticator requestPlayerAuthenticator) {
        this.roomUseCases = roomUseCases;
        this.requestPlayerAuthenticator = requestPlayerAuthenticator;
    }

    @Override
    public void registerRoutes(Javalin server) {
        server.get("/api/rooms", this::listRooms);
        server.post("/api/rooms", this::createRoom);
        server.get("/api/rooms/{code}", this::showRoom);
        server.post("/api/rooms/{code}/join", this::joinRoom);
        server.post("/api/rooms/{code}/moves", this::playMove);
    }

    private void listRooms(Context requestContext) throws IOException {
        requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        jsonResponseWriter.writeResponse(requestContext, HttpStatus.OK,
                chessGameJsonSerializer.serializeGames(roomUseCases.listRooms().listRooms()));
    }

    private void createRoom(Context requestContext) throws IOException {
        AuthenticatedPlayer creator = requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        JsonRequestReader requestReader = new JsonRequestReader(requestContext.body());
        ChessGame createdGame = roomUseCases.createRoom().createRoom(creator.nickname(),
                requestReader.readInteger("timeControl", DEFAULT_TIME_CONTROL_MINUTES),
                requestReader.readBoolean("bot"));
        writeGame(requestContext, HttpStatus.CREATED, createdGame);
    }

    private void showRoom(Context requestContext) throws IOException {
        requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        writeGame(requestContext, HttpStatus.OK,
                roomUseCases.findRoomByCode().findRoomByCode(requestContext.pathParam(ROOM_CODE_PARAMETER)));
    }

    private void joinRoom(Context requestContext) throws IOException {
        AuthenticatedPlayer joiningPlayer = requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        writeGame(requestContext, HttpStatus.OK, roomUseCases.joinRoom().joinRoom(
                requestContext.pathParam(ROOM_CODE_PARAMETER), joiningPlayer.nickname()));
    }

    private void playMove(Context requestContext) throws IOException {
        AuthenticatedPlayer movingPlayer = requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        JsonRequestReader requestReader = new JsonRequestReader(requestContext.body());
        writeGame(requestContext, HttpStatus.OK, roomUseCases.playMove().playMove(
                requestContext.pathParam(ROOM_CODE_PARAMETER), movingPlayer.nickname(),
                requestReader.readText("from"), requestReader.readText("to"),
                PromotionPiece.fromLetterOrQueen(requestReader.readText("promotion"))));
    }

    private void writeGame(Context requestContext, HttpStatus responseStatus, ChessGame game) {
        jsonResponseWriter.writeResponse(requestContext, responseStatus, chessGameJsonSerializer.serializeGame(game));
    }
}
