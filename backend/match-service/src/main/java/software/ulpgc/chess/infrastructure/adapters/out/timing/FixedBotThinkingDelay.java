package software.ulpgc.chess.infrastructure.adapters.out.timing;

import software.ulpgc.chess.architecture.ports.out.BotThinkingDelay;

import java.io.IOException;
import java.time.Duration;

/** Pauses the bot turn for a fixed time. */
public final class FixedBotThinkingDelay implements BotThinkingDelay {
    private final Duration thinkingTime;

    public FixedBotThinkingDelay(Duration thinkingTime) {
        this.thinkingTime = thinkingTime;
    }

    @Override
    public void waitBeforeBotMove() throws IOException {
        try {
            Thread.sleep(thinkingTime.toMillis());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Se interrumpió el turno del bot.", exception);
        }
    }
}
