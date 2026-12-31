package software.ulpgc.chess.infrastructure.adapters.in.http.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.infrastructure.adapters.in.http.RequestPlayerAuthenticator;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonRequestReader;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonResponseWriter;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.PlayerJsonSerializer;

import java.io.IOException;

/** Handles registration, login and the current player. */
public final class AccountController implements HttpController {
    private final AccountUseCases accountUseCases;
    private final RequestPlayerAuthenticator requestPlayerAuthenticator;
    private final PlayerJsonSerializer playerJsonSerializer = new PlayerJsonSerializer();
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter();

    public AccountController(AccountUseCases accountUseCases, RequestPlayerAuthenticator requestPlayerAuthenticator) {
        this.accountUseCases = accountUseCases;
        this.requestPlayerAuthenticator = requestPlayerAuthenticator;
    }

    @Override
    public void registerRoutes(Javalin server) {
        server.post("/api/register", this::registerPlayer);
        server.post("/api/login", this::loginPlayer);
        server.get("/api/me", this::showCurrentPlayer);
    }

    private void registerPlayer(Context requestContext) throws IOException {
        JsonRequestReader requestReader = new JsonRequestReader(requestContext.body());
        LoginSession loginSession = accountUseCases.registerPlayer().registerPlayer(
                requestReader.readText("username"), requestReader.readText("password"));
        jsonResponseWriter.writeResponse(requestContext, HttpStatus.CREATED,
                playerJsonSerializer.serializeLoginSession(loginSession));
    }

    private void loginPlayer(Context requestContext) throws IOException {
        JsonRequestReader requestReader = new JsonRequestReader(requestContext.body());
        LoginSession loginSession = accountUseCases.loginPlayer().loginPlayer(
                requestReader.readText("username"), requestReader.readText("password"));
        jsonResponseWriter.writeResponse(requestContext, HttpStatus.OK,
                playerJsonSerializer.serializeLoginSession(loginSession));
    }

    private void showCurrentPlayer(Context requestContext) throws IOException {
        AuthenticatedPlayer currentPlayer = requestPlayerAuthenticator.authenticatePlayerOf(requestContext);
        jsonResponseWriter.writeResponse(requestContext, HttpStatus.OK,
                playerJsonSerializer.serializePlayer(currentPlayer));
    }
}
