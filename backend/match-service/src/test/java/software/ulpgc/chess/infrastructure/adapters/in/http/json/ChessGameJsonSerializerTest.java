package software.ulpgc.chess.infrastructure.adapters.in.http.json;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.ChessGame;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ChessGameJsonSerializerTest {
    private final ChessGameJsonSerializer chessGameJsonSerializer = new ChessGameJsonSerializer();

    @Test
    void writesTheRoomFieldsDefinedInTheContract() {
        ChessGame game = new ChessGame("game-id", "ABC123", "white-player", null,
                Instant.parse("2026-01-01T10:00:00Z"), 5, false);

        String gameJson = chessGameJsonSerializer.serializeGame(game);

        assertTrue(gameJson.startsWith("{\"id\":\"game-id\",\"code\":\"ABC123\",\"white\":\"white-player\","
                + "\"black\":null,\"createdAt\":\"2026-01-01T10:00:00Z\",\"timeControlMinutes\":5,\"botGame\":false,"
                + "\"whiteTimeMillis\":300000,\"blackTimeMillis\":300000,\"status\":\"WAITING\","));
        assertTrue(gameJson.contains("\"board\":[\"bR\",\"bN\",\"bB\",\"bQ\",\"bK\","));
        assertTrue(gameJson.endsWith("\"moves\":[]}"));
    }
}
