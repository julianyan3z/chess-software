# Contrato HTTP de Chess Rooms

La interfaz web y el backend usan JSON sobre el mismo origen, normalmente `http://localhost:8080`. Las rutas protegidas requieren la cabecera `Authorization: Bearer <token>`.

## Autenticación

### `POST /api/register` y `POST /api/login`

Entrada:

```json
{
  "username": "jugador1",
  "password": "contraseña-segura"
}
```

Registro devuelve `201 Created`; inicio de sesión devuelve `200 OK`. Ambos devuelven un token y el perfil:

```json
{
  "token": "token-de-sesion",
  "player": {
    "userId": "identificador",
    "username": "jugador1",
    "nickname": "jugador1"
  }
}
```

### `GET /api/me`

Requiere autenticación. Devuelve `userId`, `username` y `nickname` del usuario actual.

### `GET /api/me/statistics`

Requiere autenticación. Devuelve los resultados del usuario actual en sus partidas terminadas, incluidas las jugadas contra el bot:

```json
{
  "wonGames": 2,
  "lostGames": 1,
  "drawnGames": 0
}
```

## Salas y partidas

### `GET /api/health`

No requiere autenticación. Devuelve `{"status":"ok"}` y añade la cabecera `X-Backend-Instance` para identificar la réplica que respondió.

### `GET /api/rooms` y `GET /api/matches`

Requieren autenticación. Devuelven un arreglo de salas con el mismo formato descrito abajo. `/api/matches` es un alias de consulta.

### `POST /api/rooms`

Requiere autenticación. Crea una sala y devuelve `201 Created` con el estado inicial. `timeControl` es opcional, usa minutos y acepta `3`, `5`, `10` o `30`; si se omite usa `10`. `bot` es opcional y por defecto es `false`.

```json
{
  "timeControl": 5,
  "bot": false
}
```

### `GET /api/rooms/{code}`

Requiere autenticación. Devuelve el estado actual. Si no existe el código, devuelve `404 Not Found`.

### `POST /api/rooms/{code}/join`

Requiere autenticación. El cuerpo puede estar vacío (`{}`). Añade al usuario como jugador negro y devuelve el estado actualizado. Una sala ocupada responde `409 Conflict`.

### `POST /api/rooms/{code}/moves`

Requiere autenticación. Envía las casillas de origen y destino, usando coordenadas algebraicas:

```json
{
  "from": "e2",
  "to": "e4"
}
```

`promotion` es opcional y solo se usa cuando un peón llega a la última fila: `Q` (dama), `R` (torre), `B` (alfil) o `N` (caballo). Si se omite, el peón se convierte en dama; otro valor responde `400 Bad Request`.

Devuelve el estado actualizado. Una jugada inválida responde `400 Bad Request`; una sala inexistente responde `404 Not Found`; una partida terminada o un conflicto de actualización responde `409 Conflict`.

### `GET /api/matches/{id}`

Requiere autenticación. Busca una partida por su identificador (`id`) y devuelve el mismo objeto que la consulta de sala. Si no existe, devuelve `404 Not Found`.

## Objeto de sala

Las consultas y operaciones de sala devuelven un objeto con estos campos:

| Campo | Tipo | Significado |
| --- | --- | --- |
| `id`, `code` | texto | Identificador de partida y código para compartir. |
| `white`, `black` | texto o `null` | Nombres de los jugadores. `black` es `null` mientras espera rival. |
| `createdAt` | texto | Fecha y hora ISO-8601 de creación. |
| `timeControlMinutes` | número | Duración inicial del reloj. |
| `botGame` | booleano | Indica si juega el bot. |
| `whiteTimeMillis`, `blackTimeMillis` | número | Tiempo restante en milisegundos. |
| `status` | texto | `WAITING`, `ACTIVE` o `FINISHED`. |
| `finishReason` | texto o `null` | `CHECKMATE`, `STALEMATE`, `TIMEOUT` o `null`. |
| `winner`, `finishMessage` | texto o `null` | Ganador y mensaje del resultado, cuando proceda. |
| `turn` | texto | `WHITE` o `BLACK`. |
| `currentPlayer` | texto | Nombre del jugador al que le toca. |
| `check` | booleano | Indica si algún rey está en jaque. |
| `checkedPlayer` | texto o `null` | Nombre del jugador en jaque. |
| `board` | arreglo de 64 textos | Tablero por filas, desde la esquina superior izquierda; pieza como `wP`, `bK`, etc., o texto vacío. |
| `moves` | arreglo de textos | Movimientos registrados como origen y destino, por ejemplo `e2e4`. Una promoción añade la pieza elegida, por ejemplo `e7e8q`. |

## Errores

Las respuestas de error usan este formato:

```json
{
  "error": "Descripción del problema"
}
```

Los códigos usados son `400` para datos o jugadas inválidas, `401` para sesión ausente, caducada o inválida, `404` para salas o partidas que no existen, `409` para conflictos o partidas ya terminadas y `500` para errores internos.
