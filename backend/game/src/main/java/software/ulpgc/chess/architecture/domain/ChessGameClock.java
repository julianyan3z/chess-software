package software.ulpgc.chess.architecture.domain;

import java.time.Duration;
import java.time.Instant;

/** Tracks the remaining time for each player in a chess game. */
final class ChessGameClock {
    private long whiteMillis;
    private long blackMillis;
    private Instant startedAt;

    ChessGameClock(long whiteMillis, long blackMillis, Instant startedAt) {
        this.whiteMillis = whiteMillis;
        this.blackMillis = blackMillis;
        this.startedAt = startedAt;
    }

    void start() {
        startedAt = Instant.now();
    }

    void update(boolean whiteTurn, boolean waiting, boolean finished, Instant now) {
        if (startedAt == null || waiting || finished) {
            return;
        }

        long elapsed = elapsedSince(startedAt, now);
        if (whiteTurn) {
            whiteMillis = Math.max(0, whiteMillis - elapsed);
        } else {
            blackMillis = Math.max(0, blackMillis - elapsed);
        }
        startedAt = now;
    }

    long timeLeft(boolean whiteSide, boolean whiteTurn, boolean waiting, boolean finished) {
        long remaining = whiteSide ? whiteMillis : blackMillis;
        if (startedAt != null && !waiting && !finished && whiteTurn == whiteSide) {
            remaining -= elapsedSince(startedAt, Instant.now());
        }
        return Math.max(0, remaining);
    }

    private long elapsedSince(Instant start, Instant end) {
        return Math.max(0, Duration.between(start, end).toMillis());
    }

    long whiteMillis() {
        return whiteMillis;
    }

    long blackMillis() {
        return blackMillis;
    }

    Instant startedAt() {
        return startedAt;
    }
}
