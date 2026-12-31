package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.UserAccount;

import java.io.IOException;
import java.util.Optional;

/** Stores the credentials of each account. */
public interface UserAccountRepository {
    Optional<UserAccount> findByUsername(String username) throws IOException;

    Optional<UserAccount> findByUserId(String userId) throws IOException;

    void save(UserAccount userAccount) throws IOException;
}
