package software.ulpgc.chess.infrastructure.adapters.in.http.json;

import java.util.List;
import java.util.StringJoiner;

/** Builds a JSON object field by field. */
final class JsonObjectBuilder {
    private final JsonTextEscaper jsonTextEscaper = new JsonTextEscaper();
    private final StringJoiner jsonFields = new StringJoiner(",", "{", "}");

    JsonObjectBuilder addText(String fieldName, String text) {
        return addRawJson(fieldName, jsonTextEscaper.toJsonText(text));
    }

    JsonObjectBuilder addNumber(String fieldName, long number) {
        return addRawJson(fieldName, String.valueOf(number));
    }

    JsonObjectBuilder addBoolean(String fieldName, boolean value) {
        return addRawJson(fieldName, String.valueOf(value));
    }

    JsonObjectBuilder addTextList(String fieldName, List<String> texts) {
        StringJoiner jsonTexts = new StringJoiner(",", "[", "]");
        texts.forEach(text -> jsonTexts.add(jsonTextEscaper.toJsonText(text)));
        return addRawJson(fieldName, jsonTexts.toString());
    }

    /** Adds a value that is already written as JSON. */
    JsonObjectBuilder addRawJson(String fieldName, String jsonValue) {
        jsonFields.add(jsonTextEscaper.toJsonText(fieldName) + ":" + jsonValue);
        return this;
    }

    String build() {
        return jsonFields.toString();
    }
}
