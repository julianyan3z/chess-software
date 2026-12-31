package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.HashedPassword;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.in.RegisterPlayerUseCase;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.PlayerRepository;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;

import java.io.IOException;
import java.util.UUID;

/** Registers a new player with an account, a public profile and an open session. */
public final class RegisterPlayerService implements RegisterPlayerUseCase {
    private final AccountCredentialsValidator credentialsValidator = new AccountCredentialsValidator();
    private final AuthRepository authRepository;
    private final PlayerRepository playerRepository;
    private final PasswordHasher passwordHasher;
    private final PlayerSessionCreator playerSessionCreator;

    public RegisterPlayerService(AuthRepository authRepository,
                                 PlayerRepository playerRepository,
                                 PasswordHasher passwordHasher, PlayerSessionCreator playerSessionCreator) {
        this.authRepository = authRepository;
        this.playerRepository = playerRepository;
        this.passwordHasher = passwordHasher;
        this.playerSessionCreator = playerSessionCreator;
    }

    @Override
    public LoginSession registerPlayer(String username, String password) throws IOException {
        String cleanUsername = credentialsValidator.validateAndCleanUsername(username);
        credentialsValidator.validatePassword(password);
        checkUsernameIsAvailable(cleanUsername);

        String userId = UUID.randomUUID().toString();
        HashedPassword hashedPassword = passwordHasher.hashPassword(password);
        authRepository.saveUser(new UserAccount(
                userId, cleanUsername, hashedPassword.salt(), hashedPassword.hash()));
        playerRepository.createProfile(userId, cleanUsername);
        return playerSessionCreator.createSessionFor(new AuthenticatedPlayer(userId, cleanUsername, cleanUsername));
    }

    private void checkUsernameIsAvailable(String username) throws IOException {
        if (authRepository.usernameExists(username)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        }
    }
}
