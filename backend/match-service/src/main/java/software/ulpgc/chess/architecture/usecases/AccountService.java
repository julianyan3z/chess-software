package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;
import software.ulpgc.chess.architecture.ports.out.PlayerRepository;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

/** Registers players and issues opaque sessions stored as hashes. */
public final class AccountService implements AccountUseCases {
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final AuthRepository auth;
    private final PlayerRepository players;

    public AccountService(AuthRepository auth, PlayerRepository players) { this.auth=auth; this.players=players; }

    @Override
    public LoginSession register(String username, String password) throws IOException {
        String clean = validateUsername(username);
        validatePassword(password);
        if(auth.usernameExists(clean)) throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        byte[] salt=new byte[16]; RANDOM.nextBytes(salt);
        String saltText=Base64.getEncoder().encodeToString(salt);
        String id=UUID.randomUUID().toString();
        auth.saveUser(new UserAccount(id,clean,saltText,hash(password.toCharArray(),salt)));
        players.createProfile(id,clean);
        return newSession(new AuthenticatedPlayer(id,clean,clean));
    }

    @Override
    public LoginSession login(String username, String password) throws IOException {
        if(username==null || password==null) throw invalidCredentials();
        UserAccount user=auth.findUserByUsername(username.trim()).orElseThrow(AccountService::invalidCredentials);
        byte[] salt=Base64.getDecoder().decode(user.passwordSalt());
        byte[] actual=Base64.getDecoder().decode(hash(password.toCharArray(),salt));
        byte[] expected=Base64.getDecoder().decode(user.passwordHash());
        if(!MessageDigest.isEqual(actual,expected)) throw invalidCredentials();
        PlayerProfile profile=players.findByUserId(user.id()).orElseThrow(() -> new IllegalStateException("El perfil del usuario no existe."));
        return newSession(new AuthenticatedPlayer(user.id(),user.username(),profile.nickname()));
    }

    @Override
    public AuthenticatedPlayer authenticate(String token) throws IOException {
        if(token==null || token.isBlank()) throw new IllegalArgumentException("Inicia sesión para continuar.");
        String id=auth.findUserIdBySession(sha256(token),Instant.now()).orElseThrow(() -> new IllegalArgumentException("La sesión ha caducado. Vuelve a iniciar sesión."));
        UserAccount user=auth.findUserById(id).orElseThrow(AccountService::invalidCredentials);
        PlayerProfile profile=players.findByUserId(id).orElseThrow(AccountService::invalidCredentials);
        return new AuthenticatedPlayer(id,user.username(),profile.nickname());
    }

    private LoginSession newSession(AuthenticatedPlayer player) throws IOException {
        byte[] tokenBytes=new byte[32]; RANDOM.nextBytes(tokenBytes);
        String token=Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        auth.saveSession(sha256(token),player.userId(),Instant.now().plus(7, ChronoUnit.DAYS));
        return new LoginSession(token,player);
    }
    private static String hash(char[] password, byte[] salt) {
        PBEKeySpec spec=new PBEKeySpec(password,salt,ITERATIONS,KEY_BITS);
        try { return Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded()); }
        catch(Exception e) { throw new IllegalStateException("No se pudo proteger la contraseña.",e); }
        finally { spec.clearPassword(); java.util.Arrays.fill(password,'\0'); }
    }
    private static String sha256(String text) {
        try { return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8))); }
        catch(Exception e) { throw new IllegalStateException(e); }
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
