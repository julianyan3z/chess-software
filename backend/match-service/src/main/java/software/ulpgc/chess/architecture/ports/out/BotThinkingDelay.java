package software.ulpgc.chess.architecture.ports.out;

import java.io.IOException;

/** Makes the bot wait before answering, so that people can follow the game. */
public interface BotThinkingDelay {
    void waitBeforeBotMove() throws IOException;
}
