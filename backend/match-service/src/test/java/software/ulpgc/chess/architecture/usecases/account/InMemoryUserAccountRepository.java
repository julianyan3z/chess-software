package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.out.UserAccountRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Test double that keeps the accounts in memory. */
final class InMemoryUserAccountRepository implements UserAccountRepository {
    private final Map<String, UserAccount> accountsByUserId = new HashMap<>();

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return accountsByUserId.values().stream()
                .filter(userAccount -> userAccount.username().equalsIgnoreCase(username))
                .findFirst();
    }

    @Override
    public Optional<UserAccount> findByUserId(String userId) {
        return Optional.ofNullable(accountsByUserId.get(userId));
    }

    @Override
    public void save(UserAccount userAccount) {
        accountsByUserId.put(userAccount.userId(), userAccount);
    }
}
