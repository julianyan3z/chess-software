package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.ports.out.BotThinkingDelay;

import java.io.IOException;

/** Plays the bot move after a player has moved in a game against it. */
public final class BotTurnPlayer {
    private static final String ACTIVE_STATUS = "ACTIVE";
    private final BotThinkingDelay botThinkingDelay;

    public BotTurnPlayer(BotThinkingDelay botThinkingDelay) {
        this.botThinkingDelay = botThinkingDelay;
    }

    void playBotTurnIfNeeded(ChessGame game) throws IOException {
        boolean shouldBotAnswer = game.botGame() && ACTIVE_STATUS.equals(game.status());
        if (shouldBotAnswer) {
            botThinkingDelay.waitBeforeBotMove();
            game.playBotMove();
        }
    }
}
