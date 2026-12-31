package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.domain.ChessGame;

import java.io.IOException;

/** Finds a registered game from its identifier. */
public interface FindMatchByIdUseCase {
    ChessGame findMatchById(String matchId) throws IOException;
}
