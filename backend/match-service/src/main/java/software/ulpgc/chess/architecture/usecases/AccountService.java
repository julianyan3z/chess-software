package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.HashedPassword;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.PlayerRepository;
import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/** Registers players and issues opaque sessions stored as hashes. */
public final class AccountService implements AccountUseCases {
    private final AuthRepository auth;
    private final PlayerRepository players;
    private final PasswordHasher passwordHasher;
    private final SessionTokenGenerator sessionTokenGenerator;

    public AccountService(AuthRepository auth, PlayerRepository players, PasswordHasher passwordHasher,
                          SessionTokenGenerator sessionTokenGenerator) {
        this.auth = auth;
        this.players = players;
        this.passwordHasher = passwordHasher;
        this.sessionTokenGenerator = sessionTokenGenerator;
    }

    @Override
    public LoginSession register(String username, String password) throws IOException {
        String clean = validateUsername(username);
        validatePassword(password);
        if(auth.usernameExists(clean)) throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        HashedPassword hashedPassword = passwordHasher.hashPassword(password);
        String id=UUID.randomUUID().toString();
        auth.saveUser(new UserAccount(id,clean,hashedPassword.salt(),hashedPassword.hash()));
        players.createProfile(id,clean);
        return newSession(new AuthenticatedPlayer(id,clean,clean));
    }

    @Override
    public LoginSession login(String username, String password) throws IOException {
        if(username==null || password==null) throw invalidCredentials();
        UserAccount user=auth.findUserByUsername(username.trim()).orElseThrow(AccountService::invalidCredentials);
        HashedPassword hashedPassword = new HashedPassword(user.passwordSalt(), user.passwordHash());
        if(!passwordHasher.matchesPassword(password, hashedPassword)) throw invalidCredentials();
        PlayerProfile profile=players.findByUserId(user.id()).orElseThrow(() -> new IllegalStateException("El perfil del usuario no existe."));
        return newSession(new AuthenticatedPlayer(user.id(),user.username(),profile.nickname()));
    }

    @Override
    public AuthenticatedPlayer authenticate(String token) throws IOException {
        if(token==null || token.isBlank()) throw new IllegalArgumentException("Inicia sesión para continuar.");
        String id=auth.findUserIdBySession(sessionTokenGenerator.hashSessionToken(token),Instant.now()).orElseThrow(() -> new IllegalArgumentException("La sesión ha caducado. Vuelve a iniciar sesión."));
        UserAccount user=auth.findUserById(id).orElseThrow(AccountService::invalidCredentials);
        PlayerProfile profile=players.findByUserId(id).orElseThrow(AccountService::invalidCredentials);
        return new AuthenticatedPlayer(id,user.username(),profile.nickname());
    }

    private LoginSession newSession(AuthenticatedPlayer player) throws IOException {
        String token = sessionTokenGenerator.generateSessionToken();
        auth.saveSession(sessionTokenGenerator.hashSessionToken(token),player.userId(),Instant.now().plus(7, ChronoUnit.DAYS));
        return new LoginSession(token,player);
    }
    private static String validateUsername(String value) {
        if(value==null) throw new IllegalArgumentException("El usuario debe tener entre 3 y 24 letras, números o guiones bajos.");
        String clean=value.trim();
        if(!clean.matches("[A-Za-z0-9_]{3,24}")) throw new IllegalArgumentException("El usuario debe tener entre 3 y 24 letras, números o guiones bajos.");
        return clean;
    }
    private static void validatePassword(String value) {
        if(value==null || value.length()<8 || value.length()>128) throw new IllegalArgumentException("La contraseña debe tener entre 8 y 128 caracteres.");
    }
    private static IllegalArgumentException invalidCredentials() { return new IllegalArgumentException("Usuario o contraseña incorrectos."); }
}
