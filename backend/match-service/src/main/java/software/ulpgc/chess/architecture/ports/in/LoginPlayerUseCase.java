package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.LoginSession;

import java.io.IOException;

/** Opens a session for an existing account. */
public interface LoginPlayerUseCase {
    LoginSession loginPlayer(String username, String password) throws IOException;
}
