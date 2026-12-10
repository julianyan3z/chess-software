# Chess Rooms

Proyecto de ajedrez en Java 17 con web servida desde Javalin, API HTTP, cuentas, salas, reloj y un bot sencillo. El módulo de dominio y las reglas actuales se mantienen; la interfaz se abre en el navegador.

## Arranque

Necesitas Docker Desktop con Compose. Desde la raíz del proyecto ejecuta:

```powershell
docker compose up --build --scale chess-backend=2 -d
```

Después abre `http://localhost:8080` o ejecuta `.un-frontend.ps1`, que abre esa dirección en el navegador predeterminado. Regístrate y crea una sala; para probar dos jugadores, abre otra ventana privada del navegador y usa otra cuenta. También puedes jugar contra el bot. Hay controles de 3, 5, 10 y 30 minutos.

La web, API Gateway, NGINX y los dos backends corren en Docker. Las tres bases SQLite están en el volumen `chess-sqlite`: `auth.db` guarda credenciales protegidas y sesiones, `player.db` guarda perfiles y `match.db` guarda partidas, movimientos y relojes. `docker compose down` detiene los servicios sin borrar la base de datos. No uses `docker compose down -v` salvo que quieras eliminarla.

Para levantar una sola instancia local sin el gateway, ejecuta `.un-backend.ps1`; luego abre `http://localhost:8080`. No se puede iniciar esa opción local mientras Docker tenga ocupado el puerto 8080.

## Qué hace Kong y por qué está `kong/kong.yml`

Kong es el API Gateway. El archivo YAML es su configuración declarativa: Compose lo monta dentro del contenedor para que Kong sepa a dónde enviar cada petición. La ruta `/api` pasa por el límite de 120 solicitudes por minuto; la ruta `/` deja pasar la web y sus recursos estáticos. Kong reenvía ambas a NGINX. NGINX reparte las peticiones del API entre las réplicas Java.

```text
Navegador → Kong (puerto 8080) → NGINX → backend Java x 2 → SQLite
```

Puedes ver el reparto en la cabecera `X-Backend-Instance` de las respuestas de la API. NGINX usa round-robin. Las réplicas comparten el volumen SQLite en un solo equipo, lo que vale para esta demostración académica; SQLite no está pensado para compartir así en varios servidores.

## Estructura principal

```text
backend/game/                                  reglas y estado de ajedrez
backend/match-service/                         API Javalin, casos de uso y persistencia
  src/main/java/.../infrastructure/dialect/    consultas y tablas de SQLite
    SqliteDialect.java
  src/main/java/.../infrastructure/adapters/  adaptadores HTTP y SQLite
  src/main/resources/public/                   web servida por Javalin
    index.html, style.css, app.js
frontend/desktop-client/                       módulo Swing anterior, ya no se usa
nginx/default.conf                             balanceador de backends
kong/kong.yml                                  rutas del API Gateway
compose.yaml                                   servicios y volumen Docker
```

`SqliteDialect` concentra las sentencias y definiciones de tablas específicas de SQLite; `SqliteRoomRepository` y `SqliteIdentityRepository` las ejecutan a través de JDBC. Las capas de casos de uso dependen de puertos y no conocen las consultas SQL.

## Cuentas, partidas y límites

- El registro e inicio de sesión usa una página web con pestañas y formularios claros. Las contraseñas se guardan derivadas con PBKDF2 y las sesiones se almacenan como hashes.
- Las salas admiten dos cuentas y guardan sus movimientos en SQLite compartido.
- Cada reloj tiene 3, 5, 10 o 30 minutos y se conserva al reiniciar el backend.
- El bot responde con una jugada aleatoria permitida por las reglas implementadas.
- Se detecta el jaque, pero todavía no se implementan todas las reglas oficiales: no se evita dejar el propio rey en jaque, ni se resuelven jaque mate, enroque, promoción o en passant. El bot tampoco tiene niveles de dificultad.

## API

La web y el backend usan el mismo origen `http://localhost:8080`. Salvo `GET /api/health`, `POST /api/register` y `POST /api/login`, las rutas requieren `Authorization: Bearer <token>`.

| Ruta | Uso |
| --- | --- |
| `GET /api/health` | Estado y nombre de la réplica. |
| `POST /api/register` / `POST /api/login` | Crear cuenta o iniciar sesión. |
| `GET /api/me` | Consultar la sesión actual. |
| `GET /api/rooms` | Listar salas. |
| `POST /api/rooms` | Crear sala; cuerpo con `timeControl` y `bot`. |
| `GET /api/rooms/{code}` | Consultar tablero, reloj e historial. |
| `POST /api/rooms/{code}/join` | Unirse a una sala. |
| `POST /api/rooms/{code}/moves` | Enviar origen y destino, por ejemplo `e2` y `e4`. |
