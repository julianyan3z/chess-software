package software.ulpgc.chess.infrastructure.adapters.out.security;

import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/** Creates random session tokens and hashes them with SHA-256. */
public final class SecureRandomSessionTokenGenerator implements SessionTokenGenerator {
    private static final int TOKEN_LENGTH_IN_BYTES = 32;
    private static final String TOKEN_HASH_ALGORITHM = "SHA-256";
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateSessionToken() {
        byte[] tokenBytes = new byte[TOKEN_LENGTH_IN_BYTES];
        secureRandom.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    @Override
    public String hashSessionToken(String sessionToken) {
        try {
            byte[] tokenHash = MessageDigest.getInstance(TOKEN_HASH_ALGORITHM)
                    .digest(sessionToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(tokenHash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
