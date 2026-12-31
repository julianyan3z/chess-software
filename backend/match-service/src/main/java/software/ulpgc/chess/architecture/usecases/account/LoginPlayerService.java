package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.HashedPassword;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.in.LoginPlayerUseCase;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.PlayerRepository;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;

import java.io.IOException;

/** Checks the credentials of a player and opens a new session. */
public final class LoginPlayerService implements LoginPlayerUseCase {
    private final AuthRepository authRepository;
    private final PlayerRepository playerRepository;
    private final PasswordHasher passwordHasher;
    private final PlayerSessionCreator playerSessionCreator;

    public LoginPlayerService(AuthRepository authRepository,
                              PlayerRepository playerRepository,
                              PasswordHasher passwordHasher, PlayerSessionCreator playerSessionCreator) {
        this.authRepository = authRepository;
        this.playerRepository = playerRepository;
        this.passwordHasher = passwordHasher;
        this.playerSessionCreator = playerSessionCreator;
    }

    @Override
    public LoginSession loginPlayer(String username, String password) throws IOException {
        UserAccount userAccount = findAccountWithCredentials(username, password);
        PlayerProfile playerProfile = playerRepository.findByUserId(userAccount.id())
                .orElseThrow(() -> new IllegalStateException("El perfil del usuario no existe."));
        return playerSessionCreator.createSessionFor(new AuthenticatedPlayer(
                userAccount.id(), userAccount.username(), playerProfile.nickname()));
    }

    private UserAccount findAccountWithCredentials(String username, String password) throws IOException {
        if (username == null || password == null) {
            throw createInvalidCredentialsException();
        }
        return authRepository.findUserByUsername(username.trim())
                .filter(userAccount -> hasPassword(userAccount, password))
                .orElseThrow(LoginPlayerService::createInvalidCredentialsException);
    }

    private boolean hasPassword(UserAccount userAccount, String password) {
        HashedPassword hashedPassword = new HashedPassword(userAccount.passwordSalt(), userAccount.passwordHash());
        return passwordHasher.matchesPassword(password, hashedPassword);
    }

    private static IllegalArgumentException createInvalidCredentialsException() {
        return new IllegalArgumentException("Usuario o contraseña incorrectos.");
    }
}
