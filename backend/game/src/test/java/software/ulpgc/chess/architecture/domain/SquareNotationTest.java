package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SquareNotationTest {
    @Test
    void convertsBoardCorners() {
        assertEquals(0, SquareNotation.toBoardIndex("a8"));
        assertEquals(63, SquareNotation.toBoardIndex("H1"));
    }

    @Test
    void everySquareNameReturnsToItsBoardIndex() {
        for (int boardIndex = 0; boardIndex < 64; boardIndex++) {
            assertEquals(boardIndex, SquareNotation.toBoardIndex(SquareNotation.toSquareName(boardIndex)));
        }
    }

    @Test
    void rejectsSquaresOutsideTheBoard() {
        assertThrows(IllegalArgumentException.class, () -> SquareNotation.toBoardIndex("i9"));
        assertThrows(IllegalArgumentException.class, () -> SquareNotation.toBoardIndex(null));
    }
}
