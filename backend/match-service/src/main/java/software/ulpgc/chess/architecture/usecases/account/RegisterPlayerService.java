package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.in.RegisterPlayerUseCase;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.PlayerProfileRepository;
import software.ulpgc.chess.architecture.ports.out.UserAccountRepository;

import java.io.IOException;
import java.util.UUID;

/** Registers a new player with an account, a public profile and an open session. */
public final class RegisterPlayerService implements RegisterPlayerUseCase {
    private final AccountCredentialsValidator credentialsValidator = new AccountCredentialsValidator();
    private final UserAccountRepository userAccountRepository;
    private final PlayerProfileRepository playerProfileRepository;
    private final PasswordHasher passwordHasher;
    private final PlayerSessionCreator playerSessionCreator;

    public RegisterPlayerService(UserAccountRepository userAccountRepository,
                                 PlayerProfileRepository playerProfileRepository,
                                 PasswordHasher passwordHasher, PlayerSessionCreator playerSessionCreator) {
        this.userAccountRepository = userAccountRepository;
        this.playerProfileRepository = playerProfileRepository;
        this.passwordHasher = passwordHasher;
        this.playerSessionCreator = playerSessionCreator;
    }

    @Override
    public LoginSession registerPlayer(String username, String password) throws IOException {
        String cleanUsername = credentialsValidator.validateAndCleanUsername(username);
        credentialsValidator.validatePassword(password);
        checkUsernameIsAvailable(cleanUsername);

        String userId = UUID.randomUUID().toString();
        userAccountRepository.save(new UserAccount(userId, cleanUsername, passwordHasher.hashPassword(password)));
        playerProfileRepository.createProfile(userId, cleanUsername);
        return playerSessionCreator.createSessionFor(new AuthenticatedPlayer(userId, cleanUsername, cleanUsername));
    }

    private void checkUsernameIsAvailable(String username) throws IOException {
        if (userAccountRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        }
    }
}
