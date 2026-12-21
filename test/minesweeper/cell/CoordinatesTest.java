package minesweeper.cell;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoordinatesTest {

    @Test
    void parsesRowThenColumnWithAnOffsetOfOne() {
        Coordinates coordinates = new Coordinates("8 3");

        assertEquals(7 * Coordinates.SIDE + 2, coordinates.getLineal());
        assertEquals("8 3", coordinates.toString());
    }

    @Test
    void acceptsAnyWhitespaceAroundAndBetweenValues() {
        assertEquals(new Coordinates("2 9").getLineal(), new Coordinates("  2   9 ").getLineal());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0 1", "1 0", "10 1", "1 10", "-1 5"})
    void rejectsValuesOutsideTheBoard(String input) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> new Coordinates(input));
        assertEquals("Coordinates must be between 1 and 9.", error.getMessage());
    }

    @Test
    void rejectsValuesThatAreNotNumbers() {
        assertThrows(NumberFormatException.class, () -> new Coordinates("a 1"));
    }

    @Test
    void linealConstructorIsTheInverseOfGetLineal() {
        for (int lineal = 0; lineal < Coordinates.SIDE * Coordinates.SIDE; lineal++) {
            assertEquals(lineal, new Coordinates(lineal).getLineal());
        }
        assertEquals("1 1", new Coordinates(0).toString());
        assertEquals("9 9", new Coordinates(80).toString());
    }

    @Test
    void cornerHasThreeNeighbours() {
        assertEquals(List.of(1, 9, 10), Coordinates.getSurrounding(0));
    }

    @Test
    void edgeHasFiveNeighbours() {
        assertEquals(List.of(0, 2, 9, 10, 11), Coordinates.getSurrounding(1));
    }

    @Test
    void centreHasEightNeighbours() {
        assertEquals(List.of(30, 31, 32, 39, 41, 48, 49, 50), Coordinates.getSurrounding(new Coordinates("5 5")));
    }

    @Test
    void neighboursNeverWrapAcrossRows() {
        // last cell of row 1 and first cell of row 2 are not neighbours
        assertFalse(Coordinates.getSurrounding(8).contains(9));
        assertFalse(Coordinates.getSurrounding(9).contains(8));
    }
}
