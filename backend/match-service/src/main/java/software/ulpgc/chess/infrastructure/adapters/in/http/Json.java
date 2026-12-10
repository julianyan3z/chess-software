package software.ulpgc.chess.infrastructure.adapters.in.http;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the simple request fields and writes string values in JSON format. */
final class Json {
    private Json() {
    }

    static String field(String json, String fieldName) {
        String expression = "\\\"" + Pattern.quote(fieldName)
                + "\\\"\\s*:\\s*(\\\"(?:\\\\.|[^\\\"])*\\\"|null)";
        Matcher matcher = Pattern.compile(expression).matcher(json);
        if (!matcher.find() || matcher.group(1).equals("null")) {
            return null;
        }

        String quotedValue = matcher.group(1);
        String value = quotedValue.substring(1, quotedValue.length() - 1);
        return value.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }

    static int integerField(String json,String name,int fallback) {
        Matcher matcher=Pattern.compile("\\\""+Pattern.quote(name)+"\\\"\\s*:\\s*(\\d+)").matcher(json);
        return matcher.find()?Integer.parseInt(matcher.group(1)):fallback;
    }
    static boolean booleanField(String json,String name) {
        Matcher matcher=Pattern.compile("\\\""+Pattern.quote(name)+"\\\"\\s*:\\s*(true|false)",Pattern.CASE_INSENSITIVE).matcher(json);
        return matcher.find() && Boolean.parseBoolean(matcher.group(1));
    }

    static String quote(String value) {
        if (value == null) {
            return "null";
        }

        StringBuilder json = new StringBuilder("\"");
        for (char character : value.toCharArray()) {
            switch (character) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                case '\n' -> json.append("\\n");
                case '\r' -> json.append("\\r");
                case '\t' -> json.append("\\t");
                default -> appendCharacter(json, character);
            }
        }
        return json.append('"').toString();
    }

    private static void appendCharacter(StringBuilder json, char character) {
        if (character < 32) {
            json.append(String.format("\\u%04x", (int) character));
        } else {
            json.append(character);
        }
    }
}
