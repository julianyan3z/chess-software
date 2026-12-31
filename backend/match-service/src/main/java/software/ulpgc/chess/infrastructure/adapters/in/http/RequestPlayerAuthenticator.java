package software.ulpgc.chess.infrastructure.adapters.in.http;

import io.javalin.http.Context;
import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.ports.in.AuthenticatePlayerUseCase;

import java.io.IOException;

/** Identifies the player who sends a request from its authorization header. */
public final class RequestPlayerAuthenticator {
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private final AuthenticatePlayerUseCase authenticatePlayerUseCase;

    public RequestPlayerAuthenticator(AuthenticatePlayerUseCase authenticatePlayerUseCase) {
        this.authenticatePlayerUseCase = authenticatePlayerUseCase;
    }

    public AuthenticatedPlayer authenticatePlayerOf(Context requestContext) throws IOException {
        return authenticatePlayerUseCase.authenticatePlayer(readSessionToken(requestContext));
    }

    private String readSessionToken(Context requestContext) {
        String authorizationHeader = requestContext.header(AUTHORIZATION_HEADER);
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return authorizationHeader.substring(BEARER_PREFIX.length());
    }
}
