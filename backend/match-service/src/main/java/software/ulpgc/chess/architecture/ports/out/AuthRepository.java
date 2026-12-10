package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.UserAccount;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

/** Stores account credentials and active login sessions. */
public interface AuthRepository {
    Optional<UserAccount> findUserByUsername(String username) throws IOException;

    Optional<UserAccount> findUserById(String userId) throws IOException;

    void saveUser(UserAccount user) throws IOException;

    void saveSession(String tokenHash, String userId, Instant expiresAt) throws IOException;

    Optional<String> findUserIdBySession(String tokenHash, Instant now) throws IOException;

    void deleteSession(String tokenHash) throws IOException;

    boolean usernameExists(String username) throws IOException;
}
