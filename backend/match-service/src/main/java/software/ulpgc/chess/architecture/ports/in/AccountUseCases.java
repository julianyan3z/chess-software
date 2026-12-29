package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;

import java.io.IOException;

/** Operations the HTTP adapter can request from the account application. */
public interface AccountUseCases {
    LoginSession register(String username, String password) throws IOException;

    LoginSession login(String username, String password) throws IOException;

    AuthenticatedPlayer authenticate(String token) throws IOException;
}
