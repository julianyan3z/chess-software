package software.ulpgc.chess.infrastructure.adapters.in.http.json;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

/** Writes JSON content in an HTTP response. */
public final class JsonResponseWriter {
    private static final String JSON_CONTENT_TYPE = "application/json; charset=utf-8";

    public void writeResponse(Context requestContext, HttpStatus responseStatus, String jsonContent) {
        requestContext.status(responseStatus).contentType(JSON_CONTENT_TYPE).result(jsonContent);
    }
}
