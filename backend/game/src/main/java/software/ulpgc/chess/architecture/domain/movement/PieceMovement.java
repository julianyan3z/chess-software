package software.ulpgc.chess.architecture.domain.movement;

/** The displacement of a piece between two board positions, from 0 (a8) to 63 (h1). */
public record PieceMovement(int sourceIndex, int targetIndex) {
    private static final int SQUARES_PER_SIDE = 8;

    public boolean staysInPlace() {
        return sourceIndex == targetIndex;
    }

    int sourceRow() {
        return sourceIndex / SQUARES_PER_SIDE;
    }

    int sourceColumn() {
        return sourceIndex % SQUARES_PER_SIDE;
    }

    int rowChange() {
        return targetIndex / SQUARES_PER_SIDE - sourceRow();
    }

    int columnChange() {
        return targetIndex % SQUARES_PER_SIDE - sourceColumn();
    }

    int rowDistance() {
        return Math.abs(rowChange());
    }

    int columnDistance() {
        return Math.abs(columnChange());
    }

    boolean isStraight() {
        return rowChange() == 0 || columnChange() == 0;
    }

    boolean isDiagonal() {
        return rowDistance() == columnDistance();
    }
}
