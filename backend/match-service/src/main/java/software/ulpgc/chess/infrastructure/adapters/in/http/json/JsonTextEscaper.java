package software.ulpgc.chess.infrastructure.adapters.in.http.json;

/** Writes text values with the quotes and escape sequences required by JSON. */
final class JsonTextEscaper {
    private static final int FIRST_PRINTABLE_CHARACTER = 32;

    String toJsonText(String text) {
        if (text == null) {
            return "null";
        }
        StringBuilder jsonText = new StringBuilder("\"");
        for (char character : text.toCharArray()) {
            jsonText.append(escapeCharacter(character));
        }
        return jsonText.append('"').toString();
    }

    private String escapeCharacter(char character) {
        return switch (character) {
            case '"' -> "\\\"";
            case '\\' -> "\\\\";
            case '\n' -> "\\n";
            case '\r' -> "\\r";
            case '\t' -> "\\t";
            default -> character < FIRST_PRINTABLE_CHARACTER
                    ? String.format("\\u%04x", (int) character)
                    : String.valueOf(character);
        };
    }
}
