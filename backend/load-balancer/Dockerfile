FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY backend ./backend
COPY frontend ./frontend
RUN mvn -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN mkdir -p /data
COPY --from=build /workspace/backend/game/target/chess-game-1.0-SNAPSHOT.jar /app/
COPY --from=build /workspace/backend/match-service/target/chess-match-service-1.0-SNAPSHOT.jar /app/
COPY --from=build /workspace/backend/match-service/target/dependency/ /app/dependency/
ENV CHESS_PORT=8080
ENV CHESS_DB_PATH=/data/match.db
EXPOSE 8080
ENTRYPOINT ["java", "-cp", "/app/*:/app/dependency/*", "software.ulpgc.chess.MatchServiceMain"]
