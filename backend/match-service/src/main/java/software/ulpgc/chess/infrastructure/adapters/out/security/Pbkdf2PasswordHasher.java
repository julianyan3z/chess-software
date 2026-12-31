package software.ulpgc.chess.infrastructure.adapters.out.security;

import software.ulpgc.chess.architecture.model.HashedPassword;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Protects passwords with PBKDF2 and a random salt. */
public final class Pbkdf2PasswordHasher implements PasswordHasher {
    private static final String KEY_DERIVATION_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATION_COUNT = 120_000;
    private static final int KEY_LENGTH_IN_BITS = 256;
    private static final int SALT_LENGTH_IN_BYTES = 16;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public HashedPassword hashPassword(String plainPassword) {
        byte[] salt = new byte[SALT_LENGTH_IN_BYTES];
        secureRandom.nextBytes(salt);
        byte[] passwordHash = derivePasswordHash(plainPassword, salt);
        Base64.Encoder base64Encoder = Base64.getEncoder();
        return new HashedPassword(base64Encoder.encodeToString(salt), base64Encoder.encodeToString(passwordHash));
    }

    @Override
    public boolean matchesPassword(String plainPassword, HashedPassword hashedPassword) {
        byte[] salt = Base64.getDecoder().decode(hashedPassword.salt());
        byte[] expectedHash = Base64.getDecoder().decode(hashedPassword.hash());
        return MessageDigest.isEqual(derivePasswordHash(plainPassword, salt), expectedHash);
    }

    private byte[] derivePasswordHash(String plainPassword, byte[] salt) {
        PBEKeySpec keySpecification =
                new PBEKeySpec(plainPassword.toCharArray(), salt, ITERATION_COUNT, KEY_LENGTH_IN_BITS);
        try {
            return SecretKeyFactory.getInstance(KEY_DERIVATION_ALGORITHM)
                    .generateSecret(keySpecification).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("No se pudo proteger la contraseña.", exception);
        } finally {
            keySpecification.clearPassword();
        }
    }
}
