package software.ulpgc.chess.client.infrastructure.adapters.out;

import software.ulpgc.chess.client.architecture.model.RoomSnapshot;
import software.ulpgc.chess.client.architecture.ports.out.ChessServerPort;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Sends the desktop client's requests to the chess server over HTTP. */
public final class HttpChessServerAdapter implements ChessServerPort {
    private final HttpClient httpClient;
    private final String baseUrl;
    private volatile String sessionToken;

    public HttpChessServerAdapter(String baseUrl) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        this.baseUrl = baseUrl.replaceAll("/$", "");
    }

    @Override public String authenticate(String username,String password,boolean register) {
        String body="{\"username\":"+JsonReader.quote(username)+",\"password\":"+JsonReader.quote(password)+"}";
        Object result=send("POST",register?"/register":"/login",body);
        if(!(result instanceof Map<?,?> values) || values.get("token")==null)
            throw new IllegalStateException("El servidor no devolvió una sesión válida.");
        sessionToken=String.valueOf(values.get("token"));
        Object player=values.get("player");
        if(player instanceof Map<?,?> details && details.get("nickname")!=null) return String.valueOf(details.get("nickname"));
        return username;
    }

    @Override
    public List<RoomSnapshot> listRooms() {
        Object response = send("GET", "/rooms", null);
        if (!(response instanceof List<?> roomList)) {
            throw new IllegalStateException("El servidor no devolvió una lista de salas.");
        }
        return roomList.stream().map(HttpChessServerAdapter::toRoomSnapshot).toList();
    }

    @Override
    public RoomSnapshot getRoom(String roomCode) {
        return toRoomSnapshot(send("GET", "/rooms/" + roomCode, null));
    }

    @Override
    public RoomSnapshot createRoom(String playerName) {
        String requestBody = "{\"playerName\":" + JsonReader.quote(playerName) + ",\"timeControl\":10,\"bot\":false}";
        return toRoomSnapshot(send("POST", "/rooms", requestBody));
    }

    @Override public RoomSnapshot createRoom(String playerName,int minutes,boolean bot) {
        String body="{\"playerName\":"+JsonReader.quote(playerName)+",\"timeControl\":"+minutes+",\"bot\":"+bot+"}";
        return toRoomSnapshot(send("POST","/rooms",body));
    }

    @Override
    public RoomSnapshot joinRoom(String roomCode, String playerName) {
        String requestBody = "{\"playerName\":" + JsonReader.quote(playerName) + "}";
        return toRoomSnapshot(send("POST", "/rooms/" + roomCode + "/join", requestBody));
    }

    @Override
    public RoomSnapshot move(String roomCode, String playerName, String from, String to) {
        String requestBody = "{"
                + "\"playerName\":" + JsonReader.quote(playerName)
                + ",\"from\":" + JsonReader.quote(from)
                + ",\"to\":" + JsonReader.quote(to)
                + "}";
        return toRoomSnapshot(send("POST", "/rooms/" + roomCode + "/moves", requestBody));
    }

    private Object send(String method, String path, String requestBody) {
        try {
            HttpRequest request = createRequest(method, path, requestBody);
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            Object responseBody = JsonReader.parse(response.body());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw serverError(response.statusCode(), responseBody);
            }
            return responseBody;
        } catch (IOException exception) {
            throw new ChessServerException(0,
                    "No se puede conectar con el backend. Comprueba que está iniciado.", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ChessServerException(0, "La petición al backend fue interrumpida.", exception);
        }
    }

    private HttpRequest createRequest(String method, String path, String requestBody) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(5));
        if(sessionToken!=null) request.header("Authorization","Bearer "+sessionToken);

        if (requestBody == null) {
            return request.method(method, HttpRequest.BodyPublishers.noBody()).build();
        }
        return request.header("Content-Type", "application/json; charset=utf-8")
                .method(method, HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
    }

    private static ChessServerException serverError(int statusCode, Object responseBody) {
        String message = "HTTP " + statusCode;
        if (responseBody instanceof Map<?, ?> responseMap && responseMap.get("error") != null) {
            message = String.valueOf(responseMap.get("error"));
        }
        return new ChessServerException(statusCode, message);
    }

    private static RoomSnapshot toRoomSnapshot(Object response) {
        if (!(response instanceof Map<?, ?> room)) {
            throw new IllegalStateException("El servidor devolvió una sala con formato incorrecto.");
        }

        return new RoomSnapshot(
                stringValue(room, "id"),
                stringValue(room, "code"),
                stringValue(room, "white"),
                stringValue(room, "black"),
                stringValue(room, "createdAt"),
                stringValue(room, "status"),
                stringValue(room, "turn"),
                stringValue(room, "currentPlayer"),
                Boolean.TRUE.equals(room.get("check")),
                stringValue(room, "checkedPlayer"),
                stringList(room, "board"),
                stringList(room, "moves"),
                numberValue(room,"timeControlMinutes",10),
                Boolean.TRUE.equals(room.get("botGame")),
                longValue(room,"whiteTimeMillis",600000),longValue(room,"blackTimeMillis",600000));
    }

    private static int numberValue(Map<?,?> values,String key,int fallback) {
        Object value=values.get(key); return value instanceof Number n?n.intValue():fallback;
    }
    private static long longValue(Map<?,?> values,String key,long fallback) {
        Object value=values.get(key); return value instanceof Number n?n.longValue():fallback;
    }

    private static String stringValue(Map<?, ?> object, String fieldName) {
        Object value = object.get(fieldName);
        return value == null ? null : String.valueOf(value);
    }

    private static List<String> stringList(Map<?, ?> object, String fieldName) {
        Object value = object.get(fieldName);
        if (!(value instanceof List<?> values)) {
            return List.of();
        }
        return values.stream()
                .map(item -> item == null ? "" : String.valueOf(item))
                .toList();
    }

    public static final class ChessServerException extends RuntimeException {
        private final int status;

        ChessServerException(int status, String message) {
            super(message);
            this.status = status;
        }

        ChessServerException(int status, String message, Throwable cause) {
            super(message, cause);
            this.status = status;
        }

        public int status() {
            return status;
        }
    }
}
