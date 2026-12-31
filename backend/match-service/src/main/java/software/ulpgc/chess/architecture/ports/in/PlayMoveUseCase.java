package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.domain.PromotionPiece;

import java.io.IOException;

/** Plays a move and lets the bot answer when it takes part in the game. */
public interface PlayMoveUseCase {
    /** The promotion piece is only used when a pawn reaches the last rank. */
    ChessGame playMove(String roomCode, String playerName, String originSquareName, String destinationSquareName,
                       PromotionPiece promotionPiece) throws IOException;
}
