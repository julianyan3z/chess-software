package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;

import java.io.IOException;

/** Identifies the player who owns a session token. */
public interface AuthenticatePlayerUseCase {
    AuthenticatedPlayer authenticatePlayer(String sessionToken) throws IOException;
}
