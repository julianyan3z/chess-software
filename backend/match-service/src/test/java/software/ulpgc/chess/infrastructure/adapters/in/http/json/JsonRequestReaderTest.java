package software.ulpgc.chess.infrastructure.adapters.in.http.json;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonRequestReaderTest {
    @Test
    void readsEveryKindOfField() {
        JsonRequestReader requestReader = new JsonRequestReader(
                "{\"username\": \"player \\\"one\\\"\", \"timeControl\": 5, \"bot\": true}");

        assertEquals("player \"one\"", requestReader.readText("username"));
        assertEquals(5, requestReader.readInteger("timeControl", 10));
        assertTrue(requestReader.readBoolean("bot"));
    }

    @Test
    void usesDefaultValuesForMissingFields() {
        JsonRequestReader requestReader = new JsonRequestReader("{\"username\": null}");

        assertNull(requestReader.readText("username"));
        assertNull(requestReader.readText("password"));
        assertEquals(10, requestReader.readInteger("timeControl", 10));
        assertFalse(requestReader.readBoolean("bot"));
    }
}
