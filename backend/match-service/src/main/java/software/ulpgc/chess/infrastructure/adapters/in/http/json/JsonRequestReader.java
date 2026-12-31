package software.ulpgc.chess.infrastructure.adapters.in.http.json;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads simple fields from the JSON body of a request. */
public final class JsonRequestReader {
    private static final String TEXT_VALUE_PATTERN = "\"((?:\\\\.|[^\"])*)\"";
    private static final String INTEGER_VALUE_PATTERN = "(\\d+)";
    private static final String BOOLEAN_VALUE_PATTERN = "((?i:true|false))";
    private final String requestBody;

    public JsonRequestReader(String requestBody) {
        this.requestBody = requestBody;
    }

    /** Returns the text of the field, or {@code null} when it is missing. */
    public String readText(String fieldName) {
        return findFieldValue(fieldName, TEXT_VALUE_PATTERN).map(this::unescapeText).orElse(null);
    }

    public int readInteger(String fieldName, int defaultValue) {
        return findFieldValue(fieldName, INTEGER_VALUE_PATTERN).map(Integer::parseInt).orElse(defaultValue);
    }

    public boolean readBoolean(String fieldName) {
        return findFieldValue(fieldName, BOOLEAN_VALUE_PATTERN).map(Boolean::parseBoolean).orElse(false);
    }

    private Optional<String> findFieldValue(String fieldName, String valuePattern) {
        String fieldPattern = "\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*" + valuePattern;
        Matcher fieldMatcher = Pattern.compile(fieldPattern).matcher(requestBody);
        return fieldMatcher.find() ? Optional.of(fieldMatcher.group(1)) : Optional.empty();
    }

    private String unescapeText(String escapedText) {
        return escapedText.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }
}
