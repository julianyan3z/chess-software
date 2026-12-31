package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.LoginSession;

import java.io.IOException;

/** Creates an account and opens its first session. */
public interface RegisterPlayerUseCase {
    LoginSession registerPlayer(String username, String password) throws IOException;
}
