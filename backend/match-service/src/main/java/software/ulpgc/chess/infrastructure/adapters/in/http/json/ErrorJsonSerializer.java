package software.ulpgc.chess.infrastructure.adapters.in.http.json;

/** Converts an error message to JSON. */
public final class ErrorJsonSerializer {
    public String serialize(String errorMessage) {
        return new JsonObjectBuilder().addText("error", errorMessage).build();
    }
}
