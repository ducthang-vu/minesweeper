package minesweeper.cell;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CellValueTest {

    @Test
    void getNextCountsFromSafeToEight() {
        CellValue value = CellValue.SAFE;
        String expected = "12345678";
        for (char digit : expected.toCharArray()) {
            value = value.getNext();
            assertEquals(String.valueOf(digit), value.toString());
        }
        assertEquals(CellValue.EIGHT, value);
    }

    @Test
    void getNextRejectsEightAndMine() {
        assertThrows(IllegalArgumentException.class, CellValue.EIGHT::getNext);
        assertThrows(IllegalArgumentException.class, CellValue.MINE::getNext);
    }

    @Test
    void onlyCountsAreNumbers() {
        assertFalse(CellValue.SAFE.isNumber());
        assertFalse(CellValue.MINE.isNumber());
        assertTrue(CellValue.ONE.isNumber());
        assertTrue(CellValue.EIGHT.isNumber());
    }
}
