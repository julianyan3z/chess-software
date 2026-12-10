package software.ulpgc.chess.client.infrastructure.adapters.out;

import java.util.*;

/** Small dependency-free JSON reader for the flat REST DTOs used by this client. */
final class JsonReader {
    private JsonReader() {}
    static Object parse(String json) { return new Parser(json).parse(); }
    static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> { if (c < 32) out.append(String.format("\\u%04x", (int)c)); else out.append(c); }
            }
        }
        return out.append('"').toString();
    }
    private static final class Parser {
        private final String input;
        private int index;
        Parser(String input) { this.input = input; }
        Object parse() { Object value = value(); whitespace(); if (index != input.length()) fail(); return value; }
        private Object value() {
            whitespace();
            if (index >= input.length()) return fail();
            return switch (input.charAt(index)) {
                case '{' -> object(); case '[' -> array(); case '"' -> string();
                case 't' -> literal("true", Boolean.TRUE); case 'f' -> literal("false", Boolean.FALSE);
                case 'n' -> literal("null", null); default -> number();
            };
        }
        private Map<String,Object> object() {
            index++; whitespace(); Map<String,Object> result = new LinkedHashMap<>();
            if (take('}')) return result;
            do { whitespace(); String key = string(); whitespace(); expect(':'); result.put(key, value()); whitespace(); if (take('}')) return result; expect(','); } while (true);
        }
        private List<Object> array() {
            index++; whitespace(); List<Object> result = new ArrayList<>();
            if (take(']')) return result;
            do { result.add(value()); whitespace(); if (take(']')) return result; expect(','); } while (true);
        }
        private String string() {
            expect('"'); StringBuilder result = new StringBuilder();
            while (index < input.length()) {
                char c = input.charAt(index++);
                if (c == '"') return result.toString();
                if (c != '\\') { result.append(c); continue; }
                if (index >= input.length()) return fail();
                char escaped = input.charAt(index++);
                switch (escaped) {
                    case '"', '\\', '/' -> result.append(escaped);
                    case 'b' -> result.append('\b'); case 'f' -> result.append('\f');
                    case 'n' -> result.append('\n'); case 'r' -> result.append('\r'); case 't' -> result.append('\t');
                    case 'u' -> { if (index + 4 > input.length()) return fail(); result.append((char)Integer.parseInt(input.substring(index, index + 4), 16)); index += 4; }
                    default -> { return fail(); }
                }
            }
            return fail();
        }
        private Object number() {
            int start = index;
            while (index < input.length() && "-+0123456789.eE".indexOf(input.charAt(index)) >= 0) index++;
            if (start == index) return fail();
            try { return Double.valueOf(input.substring(start, index)); } catch (NumberFormatException e) { return fail(); }
        }
        private Object literal(String token, Object result) { if (!input.startsWith(token, index)) return fail(); index += token.length(); return result; }
        private void whitespace() { while (index < input.length() && Character.isWhitespace(input.charAt(index))) index++; }
        private boolean take(char c) { if (index < input.length() && input.charAt(index) == c) { index++; return true; } return false; }
        private void expect(char c) { whitespace(); if (!take(c)) fail(); }
        private <T> T fail() { throw new IllegalArgumentException("Respuesta JSON mal formada en la posición " + index + "."); }
    }
}
