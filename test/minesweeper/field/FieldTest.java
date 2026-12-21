package minesweeper.field;

import minesweeper.cell.Coordinates;
import minesweeper.cell.ICoordinates;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests of {@link Field} through its public API only. Mines are placed with a seeded {@link Random}, so a second field
 * built with the same seed and the same first move has the same mines; revealing them on that twin shows where they
 * are.
 */
class FieldTest {

    private static final int SIDE = Coordinates.SIDE;
    private static final int CELLS = SIDE * SIDE;
    private static final ICoordinates CENTRE = new Coordinates("5 5");

    private static Field field(int mines, long seed) {
        return new Field(mines, new Random(seed));
    }

    /**
     * The 81 cells of the board, row by row, as printed by {@link Field#toString()}.
     */
    private static String cells(Field field) {
        String[] lines = field.toString().split(System.lineSeparator());
        StringBuilder result = new StringBuilder();
        for (int row = 0; row < SIDE; row++) {
            String line = lines[row + 2];
            result.append(line, 2, 2 + SIDE);
        }
        return result.toString();
    }

    /**
     * Lineal positions of the mines of a field built with these arguments and first explored at {@code first}.
     */
    private static Set<Integer> mines(int mines, long seed, ICoordinates first) {
        Field twin = field(mines, seed);
        twin.explore(first);
        twin.revealMines();
        String board = cells(twin);
        Set<Integer> result = new TreeSet<>();
        for (int i = 0; i < CELLS; i++) {
            if (board.charAt(i) == 'X') {
                result.add(i);
            }
        }
        return result;
    }

    private static long adjacentMines(int lineal, Set<Integer> mines) {
        return Coordinates.getSurrounding(lineal).stream().filter(mines::contains).count();
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 81, 82})
    void rejectsMineCountsOutsideOneToEighty(int mines) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> new Field(mines));
        assertEquals("The number of mines must be between 1 and 80", error.getMessage());
    }

    @Test
    void acceptsOneAndEightyMines() {
        assertDoesNotThrow(() -> new Field(1));
        assertDoesNotThrow(() -> new Field(80));
    }

    @Test
    void rejectsANullRandom() {
        assertThrows(NullPointerException.class, () -> new Field(10, null));
    }

    @Test
    void printsAnEmptyBoard() {
        String expected = String.join(System.lineSeparator(),
                " |123456789|",
                "-|---------|",
                "1|.........|",
                "2|.........|",
                "3|.........|",
                "4|.........|",
                "5|.........|",
                "6|.........|",
                "7|.........|",
                "8|.........|",
                "9|.........|",
                "-|---------|");
        assertEquals(expected, new Field(10).toString());
    }

    @Test
    void isPendingBeforeTheFirstExploreEvenAfterMarking() {
        Field field = field(10, 1);
        assertEquals(FieldStatus.PENDING, field.getFieldStatus());

        assertTrue(field.toggleMarkedCell(CENTRE));
        assertEquals(FieldStatus.PENDING, field.getFieldStatus());
    }

    @Test
    void sameSeedAndFirstMoveGiveTheSameMines() {
        assertEquals(mines(10, 42, CENTRE), mines(10, 42, CENTRE));
        assertNotEquals(mines(10, 42, CENTRE), mines(10, 7, CENTRE));
    }

    @Test
    void placesTheRequestedNumberOfMines() {
        for (int count = 1; count <= 80; count++) {
            assertEquals(count, mines(count, count, CENTRE).size());
        }
    }

    @Test
    void firstExploredCellIsNeverAMine() {
        // with 80 mines the first explored cell is the only safe one, so exploring it wins
        for (long seed = 0; seed < 200; seed++) {
            for (int first : new int[]{0, 8, 40, 72, 80}) {
                Field field = field(80, seed);
                assertTrue(field.explore(new Coordinates(first)));
                assertEquals(FieldStatus.WIN, field.getFieldStatus());
            }
        }
    }

    @Test
    void markingFirstDoesNotPlaceMinesOrKeepTheMarkedCellSafe() {
        for (long seed = 0; seed < 100; seed++) {
            Field field = field(80, seed);
            assertTrue(field.toggleMarkedCell(new Coordinates("1 1")));
            assertTrue(field.explore(CENTRE));
            assertEquals(FieldStatus.WIN, field.getFieldStatus());
            assertTrue(mines(80, seed, CENTRE).contains(0));
        }
    }

    @Test
    void refusedFreeOnAMarkedCellPlacesNoMines() {
        for (long seed = 0; seed < 100; seed++) {
            Field field = field(80, seed);
            field.toggleMarkedCell(new Coordinates("1 1"));

            assertFalse(field.explore(new Coordinates("1 1")));
            assertTrue(field.explore(CENTRE));
            assertEquals(FieldStatus.WIN, field.getFieldStatus());
        }
    }

    @Test
    void everyNumberIsTheCountOfAdjacentMines() {
        for (long seed = 0; seed < 200; seed++) {
            Set<Integer> mines = mines(10, seed, CENTRE);
            Field field = field(10, seed);
            field.explore(CENTRE);
            for (int i = 0; i < CELLS; i++) {
                if (!mines.contains(i)) {
                    field.explore(new Coordinates(i));
                }
            }

            String board = cells(field);
            for (int i = 0; i < CELLS; i++) {
                if (!mines.contains(i)) {
                    long count = adjacentMines(i, mines);
                    char expected = count == 0 ? '/' : (char) ('0' + count);
                    assertEquals(expected, board.charAt(i), "seed " + seed + ", cell " + i);
                }
            }
            assertEquals(FieldStatus.WIN, field.getFieldStatus());
        }
    }

    @Test
    void exploringAnEmptyCellOpensItsNeighbours() {
        int tested = 0;
        for (long seed = 0; seed < 100; seed++) {
            Field field = field(10, seed);
            field.explore(CENTRE);
            String board = cells(field);
            if (board.charAt(CENTRE.getLineal()) == '/') {
                tested++;
                for (int neighbour : Coordinates.getSurrounding(CENTRE)) {
                    assertNotEquals('.', board.charAt(neighbour), "seed " + seed);
                }
            }
        }
        assertTrue(tested > 0);
    }

    @Test
    void exploringAMineWithNoAdjacentMinesOpensOnlyThatCell() {
        int tested = 0;
        for (long seed = 0; seed < 200; seed++) {
            Set<Integer> mines = mines(5, seed, CENTRE);
            Field field = field(5, seed);
            field.explore(CENTRE);
            for (int mine : mines) {
                if (adjacentMines(mine, mines) == 0) {
                    String before = cells(field);
                    assertTrue(field.explore(new Coordinates(mine)));
                    String after = cells(field);
                    for (int i = 0; i < CELLS; i++) {
                        if (i != mine) {
                            assertEquals(before.charAt(i), after.charAt(i), "seed " + seed + ", cell " + i);
                        }
                    }
                    assertEquals('X', after.charAt(mine));
                    assertEquals(FieldStatus.LOSS, field.getFieldStatus());
                    tested++;
                    break;
                }
            }
        }
        assertTrue(tested > 0);
    }

    @Test
    void exploringAnExploredCellIsRefused() {
        Field field = field(10, 3);
        assertTrue(field.explore(CENTRE));
        assertFalse(field.explore(CENTRE));
    }

    @Test
    void exploringAMarkedCellIsRefusedAndChangesNothing() {
        for (long seed = 0; seed < 50; seed++) {
            Set<Integer> mines = mines(10, seed, CENTRE);
            Field field = field(10, seed);
            field.explore(CENTRE);
            String board = cells(field);
            int target = board.indexOf('.');
            ICoordinates coordinates = new Coordinates(target);

            assertTrue(field.toggleMarkedCell(coordinates));
            String marked = cells(field);
            assertFalse(field.explore(coordinates));
            assertEquals(marked, cells(field));

            assertTrue(field.toggleMarkedCell(coordinates));
            assertTrue(field.explore(coordinates));
            assertEquals(mines.contains(target), field.getFieldStatus() == FieldStatus.LOSS);
        }
    }

    @Test
    void exploredCellCannotBeMarked() {
        Field field = field(10, 4);
        field.explore(CENTRE);

        assertFalse(field.toggleMarkedCell(CENTRE));
    }

    @Test
    void markingExactlyTheMinesWins() {
        Set<Integer> mines = mines(10, 5, CENTRE);
        Field field = field(10, 5);
        field.explore(CENTRE);
        for (int mine : mines) {
            assertEquals(FieldStatus.PENDING, field.getFieldStatus());
            assertTrue(field.toggleMarkedCell(new Coordinates(mine)));
        }

        assertEquals(FieldStatus.WIN, field.getFieldStatus());
    }

    @Test
    void anExtraMarkPreventsTheWin() {
        Set<Integer> mines = mines(10, 6, CENTRE);
        Field field = field(10, 6);
        field.explore(CENTRE);
        mines.forEach(mine -> field.toggleMarkedCell(new Coordinates(mine)));
        int extra = cells(field).indexOf('.');
        assertTrue(extra >= 0);

        field.toggleMarkedCell(new Coordinates(extra));

        assertEquals(FieldStatus.PENDING, field.getFieldStatus());
    }

    @Test
    void steppingOnAMineLosesAndRevealsEveryMineAndWrongMark() {
        Set<Integer> mines = mines(10, 8, CENTRE);
        Field field = field(10, 8);
        field.explore(CENTRE);
        int[] sorted = mines.stream().mapToInt(Integer::intValue).toArray();
        field.toggleMarkedCell(new Coordinates(sorted[0]));
        String beforeLoss = cells(field);
        int wrongMark = -1;
        for (int i = 0; i < CELLS && wrongMark < 0; i++) {
            if (beforeLoss.charAt(i) == '.' && !mines.contains(i)) {
                wrongMark = i;
            }
        }
        assertTrue(wrongMark >= 0);
        field.toggleMarkedCell(new Coordinates(wrongMark));

        assertTrue(field.explore(new Coordinates(sorted[1])));
        assertEquals(FieldStatus.LOSS, field.getFieldStatus());

        field.revealMines();
        String board = cells(field);
        for (int i = 0; i < CELLS; i++) {
            assertEquals(mines.contains(i), board.charAt(i) == 'X', "cell " + i);
            assertEquals(i == wrongMark, board.charAt(i) == '#', "cell " + i);
        }
        assertEquals(FieldStatus.LOSS, field.getFieldStatus());
    }
}
