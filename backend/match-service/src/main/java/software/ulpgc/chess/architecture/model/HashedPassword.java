package software.ulpgc.chess.architecture.model;

/** A protected password and the salt used to calculate it. */
public record HashedPassword(String salt, String hash) {
}
