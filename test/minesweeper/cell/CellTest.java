package minesweeper.cell;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CellTest {

    private Cell cell;

    @BeforeEach
    void setUp() {
        cell = new Cell(new Coordinates(0));
    }

    @Test
    void newCellIsSafeHiddenAndUnmarked() {
        assertEquals(CellValue.SAFE, cell.getValue());
        assertEquals(CellFaceValue.BLANK, cell.getFaceValue());
        assertFalse(cell.isExplored());
        assertFalse(cell.isMarked());
        assertFalse(cell.isMine());
    }

    @Test
    void markTogglesAnUnexploredCell() {
        assertTrue(cell.mark());
        assertTrue(cell.isMarked());
        assertEquals("*", cell.toString());

        assertTrue(cell.mark());
        assertFalse(cell.isMarked());
        assertEquals(".", cell.toString());
    }

    @Test
    void exploredCellCannotBeMarked() {
        cell.explore();

        assertFalse(cell.mark());
        assertFalse(cell.isMarked());
        assertEquals("/", cell.toString());
    }

    @Test
    void exploredNumberCellCannotBeMarked() {
        cell.incrementCount();
        cell.explore();

        assertFalse(cell.mark());
        assertEquals("1", cell.toString());
    }

    @Test
    void exploreSucceedsOnlyOnce() {
        assertTrue(cell.explore());
        assertFalse(cell.explore());
    }

    @Test
    void exploringClearsTheMark() {
        cell.mark();
        cell.explore();

        assertFalse(cell.isMarked());
        assertTrue(cell.isExplored());
    }

    @Test
    void exploredMineShowsAsMine() {
        cell.setMine();
        cell.mark();
        cell.explore();

        assertEquals(CellFaceValue.MINE, cell.getFaceValue());
        assertFalse(cell.isMarked());
    }

    @Test
    void incrementCountGoesFromSafeToEightThenRefuses() {
        for (int i = 0; i < 8; i++) {
            cell.incrementCount();
        }
        assertEquals(CellValue.EIGHT, cell.getValue());
        assertThrows(IllegalStateException.class, cell::incrementCount);
    }

    @Test
    void incrementCountRefusesAMine() {
        cell.setMine();
        assertThrows(IllegalStateException.class, cell::incrementCount);
    }

    @Test
    void setMineWorksFromACountButNotTwice() {
        cell.incrementCount();
        cell.setMine();

        assertTrue(cell.isMine());
        assertThrows(IllegalStateException.class, cell::setMine);
    }
}
