# Chess Rooms

Aplicación de ajedrez en Java 17. El servidor usa Javalin, sirve la interfaz web y expone la API. Docker Compose ejecuta Kong como API Gateway, NGINX como balanceador y varias instancias del servidor.

## Requisitos

- Java 17 para ejecutar el backend fuera de Docker.
- Maven 3.9 o Docker Desktop con Docker Compose para compilar y levantar el sistema.
- Node.js para ejecutar las comprobaciones del frontend (`npm test`). El frontend no instala paquetes externos.

Dependencias principales del backend: Javalin 6.1.3, SQLite JDBC 3.49.1.0 y SLF4J 2.0.12. Las versiones exactas están declaradas en los POM de los módulos.

## Ejecutar con Docker

Requisitos: Docker Desktop con Docker Compose.

Desde la raíz del proyecto:

```powershell
docker compose -f backend/load-balancer/docker-compose.yml up --build --scale chess-backend=2 -d
```

Abre <http://localhost:8080> o ejecuta `.\scripts\open-web.ps1` en Windows. Para detenerlo:

```powershell
docker compose -f backend/load-balancer/docker-compose.yml down
```

La base de datos se guarda en el volumen Docker `chess-core2_chess-sqlite`. `down` conserva los datos; `down -v` los borra.

## Ejecutar backend y frontend localmente

El backend también se puede ejecutar como proceso Java sin Kong ni NGINX. Desde la raíz, compila los módulos:

```powershell
mvn -pl backend/match-service -am package -DskipTests
```

En Windows, arranca Javalin con:

```powershell
$env:CHESS_PORT = "8080"
$env:CHESS_DB_PATH = "data/match.db"
$env:CHESS_AUTH_DB_PATH = "data/auth.db"
$env:CHESS_PLAYER_DB_PATH = "data/player.db"
java -cp "backend\match-service\target\chess-match-service-1.0-SNAPSHOT.jar;backend\match-service\target\dependency\*;backend\game\target\chess-game-1.0-SNAPSHOT.jar" software.ulpgc.chess.MatchServiceMain
```

Javalin sirve los archivos estáticos de `frontend/` desde el mismo origen que la API, así que al arrancar ese proceso quedan disponibles ambos en <http://localhost:8080>. Para separar procesos en despliegue, Compose pone Kong y NGINX delante de las réplicas Java.

## Estructura

```text
backend/
  game/                         reglas y estado de ajedrez
  match-service/                servidor Javalin, casos de uso y SQLite
  load-balancer/
    docker-compose.yml          servicios y volumen persistente
    Dockerfile                  imagen del servidor Java
    nginx/default.conf          reparto de peticiones entre réplicas
    kong/kong.yml                rutas y límite de solicitudes del API Gateway
frontend/
  domain/                       reglas, selección de piezas y reloj
  application/                  acciones que usa la interfaz y sesión del jugador
  ports/                        contratos con el servidor y el almacenamiento
  adapters/                     transporte HTTP y almacenamiento del navegador
  ui/                           pantallas y vistas
  app.js                        composición de dependencias
  test/                         pruebas de dominio, aplicación y vistas
docs/architecture.md            esquema de componentes
scripts/open-web.ps1            abre la aplicación en el navegador
```

Las clases `...SqlStatements` guardan las sentencias SQL de cada tabla y los repositorios SQLite las ejecutan; los casos de uso del backend dependen de puertos y no contienen SQL. En el frontend, `ChessService` contiene las acciones de la aplicación, `ChessServicePort` define sus operaciones y `HttpChessService` las conecta con el adaptador HTTP. `app.js` solo monta esas dependencias e inicia la interfaz.

### Componentes del backend

- `backend/game/.../domain/ChessGame`: tablero, turnos, reloj, movimientos y resultado de la partida.
- `backend/game/.../domain/ChessRules`: decide si una jugada es legal y si queda alguna disponible.
- `backend/game/.../domain/movement`: una clase por pieza (`KnightMovementRule`, `PawnMovementRule`...), el selector que elige la regla y `CheckDetector`, que detecta el jaque.
- `backend/game/.../domain/ChessBotMoveSelector`: elige la jugada del bot.
- `backend/game/.../domain/ChessGameClock`: tiempo restante de cada jugador y comienzo del reloj.
- `backend/match-service/.../usecases/room`: una clase por acción de sala (`CreateRoomService`, `JoinRoomService`, `PlayMoveService`, `FindRoomByCodeService`, `FindMatchByIdService` y `ListRoomsService`). `BotTurnPlayer` juega el turno del bot.
- `backend/match-service/.../usecases/account`: una clase por acción de cuenta (`RegisterPlayerService`, `LoginPlayerService` y `AuthenticatePlayerService`).
- `backend/match-service/.../ports/in`: un contrato por acción, como `CreateRoomUseCase`. `RoomUseCases` y `AccountUseCases` los agrupan para el adaptador HTTP.
- `backend/match-service/.../ports/out`: contratos de persistencia (`RoomRepository`, `UserAccountRepository`, `PlayerSessionRepository`, `PlayerProfileRepository`), de seguridad (`PasswordHasher`, `SessionTokenGenerator`) y de espera del bot (`BotThinkingDelay`).
- `backend/match-service/.../adapters/in/http`: `ChessHttpServer` arranca Javalin, `RequestPlayerAuthenticator` identifica al jugador y `HttpErrorHandler` convierte las excepciones en respuestas de error.
- `backend/match-service/.../adapters/in/http/controllers`: un controlador por grupo de rutas (`AccountController`, `PlayerStatisticsController`, `RoomController`, `MatchController` y `HealthController`).
- `backend/match-service/.../adapters/in/http/json`: lectura de las peticiones y conversión de jugadores y partidas a JSON.
- `backend/match-service/.../adapters/out`: implementación de los puertos con un repositorio SQLite por tabla (`sqlite`), PBKDF2 (`security`) y una pausa fija para el bot (`timing`).
- `SqliteRoomMapper`: convierte las filas SQLite de una sala al modelo `StoredRoom` y prepara sus parámetros de persistencia.
- `backend/match-service/.../configuration`: lee la configuración (`ServerConfiguration`) y conecta los casos de uso con sus adaptadores.

### Componentes del frontend

- `frontend/app.js`: crea las dependencias e inicia la interfaz.
- `frontend/domain`: movimientos de cada pieza, destinos legales (`findLegalTargets`), selección (`PieceSelection`) y cuenta atrás (`ChessClock`). Solo sirve de ayuda visual: el backend valida siempre la jugada.
- `frontend/application`: acciones que necesita la interfaz (`ChessService`) y jugador conectado (`PlayerSession`).
- `frontend/ports`: contratos que permiten sustituir la comunicación (`ChessServicePort`) y el almacenamiento del token (`SessionTokenStoragePort`).
- `frontend/ui/screens`: una clase por pantalla (`AuthenticationScreen`, `LobbyScreen` y `GameScreen`), que `ChessRoomsInterface` conecta entre sí.
- `frontend/ui`: vistas del tablero, los relojes, los movimientos y la lista de salas.
- `frontend/adapters/BrowserSessionTokenStorage`: guarda el token en el navegador.
- `frontend/adapters/HttpChessService` y `http-api.js`: traducción del contrato a peticiones HTTP.
- `frontend/test`: pruebas sin navegador ni servidor, con adaptadores falsos para los casos de uso.

### Modelo de datos

`UserAccount` guarda identificador, nombre de usuario, salt y hash de contraseña. `PlayerProfile` contiene el nombre visible. Las estadísticas (`PlayerStatistics`) no se guardan: se calculan a partir de las partidas terminadas, así también cuentan las que acaban por tiempo sin que nadie haga una petición. `ChessGame` representa la sala/partida, sus jugadores, control de tiempo y estado; los movimientos se guardan en orden y se reproducen para reconstruir el tablero. Las sesiones guardan hashes de token. La persistencia separa esos datos en `auth.db`, `player.db` y `match.db`.

## Aportación propia

El modo contra bot permite practicar sin una segunda persona. El bot elige una jugada legal al azar, espera brevemente antes de mover y evita capturar si tiene otra jugada legal tranquila. Las marcas de destino y los avisos de jaque también ayudan a entender qué movimientos están disponibles. Son ayudas sencillas que encajan con la idea principal de crear y jugar partidas en salas.

## Comprobaciones

Desde la raíz, ejecuta `mvn test` para comprobar con JUnit las reglas, el resultado de la partida, el bot y los casos de uso. Los tests de los casos de uso sustituyen SQLite por repositorios en memoria (como `InMemoryRoomRepository` e `InMemoryUserAccountRepository`) sin cambiar ninguna clase de la aplicación.

Desde `frontend/`, ejecuta `npm test`. Estas pruebas comprueban las reglas, la selección de piezas, el reloj, los textos de estado, la sesión y las acciones de `ChessService` sin iniciar el backend.

La última ejecución terminó correctamente: 30 pruebas aprobadas y 0 fallidas.

Para la comprobación manual, levanta Docker con el comando de arriba y sigue este flujo:

1. Registra dos cuentas y abre la aplicación en dos ventanas.
2. Crea una sala con una cuenta y únete desde la otra usando el código.
3. Haz varios movimientos legales y comprueba que ambas ventanas muestran el mismo tablero.
4. Intenta enviar una jugada ilegal y comprueba que el servidor devuelve un error.
5. Consulta el estado y los movimientos guardados de la sala.
6. Reinicia los contenedores sin borrar el volumen y comprueba que la partida sigue disponible.

Las capturas de la interfaz están en [`docs/capturas`](docs/capturas/README.md).

### Resultados observados

- `GET /api/health` respondió con estado `ok`.
- En una partida de prueba, enviar `e2` a `e5` devolvió HTTP `400`; el historial siguió con cero movimientos.
- Después de ejecutar `docker compose restart`, fue posible iniciar sesión otra vez y consultar la misma sala, que conservó el estado `ACTIVE`.
- Dos sesiones de prueba crearon y ocuparon una sala; las jugadas `e2e4` y `e7e5` quedaron registradas y la sala siguió `ACTIVE`.
- Se clonó la rama `develop` en una carpeta temporal y se construyó el stack desde cero con dos instancias del backend. La página principal respondió HTTP `200` y `GET /api/health` devolvió `ok`.

## Capturas

Tablero con una pieza seleccionada y sus destinos legales marcados:

![Tablero con destinos legales](docs/capturas/tablero.png)

Sala creada con su código para invitar a otro jugador:

![Sala de juego esperando rival](docs/capturas/sala.png)

Partida contra el bot con movimientos registrados:

![Partida con historial de movimientos](docs/capturas/partida.png)

## Arquitectura Docker

```text
Navegador → Kong (:8080) → NGINX → instancias Javalin → volumen SQLite
```

Kong enruta `/api` y la web; limita el API a 120 solicitudes por minuto. NGINX distribuye peticiones entre las instancias disponibles. Todas usan tres bases SQLite en el volumen compartido: `auth.db`, `player.db` y `match.db`.

## Funcionalidad y límites

- Registro e inicio de sesión; las contraseñas se derivan con PBKDF2 y las sesiones se guardan como hashes.
- Salas para dos cuentas, historial de movimientos y relojes de 3, 5, 10 o 30 minutos.
- Modo contra un bot sencillo: espera brevemente antes de mover y, si puede, elige una jugada legal sin captura para que la partida sea más tranquila.
- Detección de jaque, jaque mate y tablas por ahogado. Se impiden las jugadas que dejan al propio rey en jaque.
- Promoción del peón: al llegar a la última fila, el jugador elige dama, torre, alfil o caballo. El bot siempre elige dama.
- Cada jugador ve sus piezas abajo: el tablero se gira para quien juega con negras. Quien solo mira la partida lo ve desde el lado de las blancas.
- Partidas ganadas, perdidas y en tablas de cada jugador, incluidas las jugadas contra el bot.

Las reglas todavía no cubren todas las situaciones oficiales: faltan el enroque y la captura al paso. El bot tiene una única estrategia sencilla y no ofrece niveles configurables.

## API

La web y el backend usan el origen `http://localhost:8080`. Excepto `GET /api/health`, `POST /api/register` y `POST /api/login`, las rutas requieren `Authorization: Bearer <token>`.

El detalle de cuerpos JSON, respuestas, estados y errores está en [docs/api-contract.md](docs/api-contract.md).

| Ruta | Uso |
| --- | --- |
| `GET /api/health` | Estado y nombre de la réplica. |
| `POST /api/register` / `POST /api/login` | Crear cuenta o iniciar sesión. |
| `GET /api/me` | Consultar la sesión actual. |
| `GET /api/me/statistics` | Consultar los resultados del jugador. |
| `GET /api/rooms` | Listar salas. |
| `POST /api/rooms` | Crear sala con control de tiempo y opción de bot. |
| `GET /api/rooms/{code}` | Consultar tablero, reloj e historial. |
| `POST /api/rooms/{code}/join` | Unirse a una sala. |
| `POST /api/rooms/{code}/moves` | Enviar una jugada. |
