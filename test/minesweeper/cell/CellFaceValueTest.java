package minesweeper.cell;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CellFaceValueTest {

    @Test
    void fromValueMapsEveryCellValue() {
        assertEquals(CellFaceValue.BLANK, CellFaceValue.fromValue(CellValue.SAFE));
        assertEquals(CellFaceValue.MINE, CellFaceValue.fromValue(CellValue.MINE));
        for (CellValue value : CellValue.values()) {
            if (value.isNumber()) {
                CellFaceValue face = CellFaceValue.fromValue(value);
                assertEquals(value.name(), face.name());
                assertEquals(value.toString(), face.toString());
            }
        }
    }

    @Test
    void onlyCountsAreNumbers() {
        assertFalse(CellFaceValue.BLANK.isNumber());
        assertFalse(CellFaceValue.EXPLORED.isNumber());
        assertFalse(CellFaceValue.MARKED.isNumber());
        assertFalse(CellFaceValue.WRONG_MARK.isNumber());
        assertFalse(CellFaceValue.MINE.isNumber());
        assertTrue(CellFaceValue.FIVE.isNumber());
    }
}
