package software.ulpgc.chess.infrastructure.adapters.in.http;

import io.javalin.http.Context;
import io.javalin.http.ExceptionHandler;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.architecture.ports.in.InvalidSessionException;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.ErrorJsonSerializer;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonResponseWriter;

import java.util.NoSuchElementException;

/** Translates application exceptions into HTTP error responses. */
final class HttpErrorHandler implements ExceptionHandler<Exception> {
    private static final String INTERNAL_ERROR_MESSAGE = "Error interno del servidor.";
    private static final String AUTHENTICATION_METHOD_HEADER = "WWW-Authenticate";
    private static final String BEARER_AUTHENTICATION = "Bearer";
    private final ErrorJsonSerializer errorJsonSerializer = new ErrorJsonSerializer();
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter();

    @Override
    public void handle(Exception exception, Context requestContext) {
        HttpStatus errorStatus = selectStatusFor(exception);
        String errorMessage = exception.getMessage();
        if (errorStatus == HttpStatus.INTERNAL_SERVER_ERROR) {
            exception.printStackTrace();
            errorMessage = INTERNAL_ERROR_MESSAGE;
        }
        if (errorStatus == HttpStatus.UNAUTHORIZED) {
            requestContext.header(AUTHENTICATION_METHOD_HEADER, BEARER_AUTHENTICATION);
        }
        jsonResponseWriter.writeResponse(requestContext, errorStatus, errorJsonSerializer.serialize(errorMessage));
    }

    private HttpStatus selectStatusFor(Exception exception) {
        if (exception instanceof InvalidSessionException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (exception instanceof NoSuchElementException) {
            return HttpStatus.NOT_FOUND;
        }
        if (exception instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (exception instanceof IllegalStateException) {
            return HttpStatus.CONFLICT;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
