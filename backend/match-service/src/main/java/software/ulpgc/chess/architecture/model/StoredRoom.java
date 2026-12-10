package software.ulpgc.chess.architecture.model;

import software.ulpgc.chess.architecture.domain.ChessGame;

/** A game loaded from storage together with its concurrency version. */
public record StoredRoom(ChessGame game, int revision) {
}
