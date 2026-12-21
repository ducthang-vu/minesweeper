package minesweeper.cell;

/**
 * Enum representing the face value of a cell of minesweeper field. The face value is the cell value seen by the player.
 */
public enum CellFaceValue {
    BLANK("."),
    ONE("1"),
    TWO("2"),
    THREE("3"),
    FOUR("4"),
    FIVE("5"),
    SIX("6"),
    SEVEN("7"),
    EIGHT("8"),
    EXPLORED("/"),
    MARKED("*"),
    WRONG_MARK("#"),
    MINE("X");

    /**
     * Get a CellFaceValue given the corresponding CellValue object.
     *
     * A SAFE value corresponds to BLANK; every other CellValue has a CellFaceValue of the same name.
     *
     * @param   value - the CellValue for which find the corresponding CellFaceValue
     * @return  the corresponding CellFaceValue
     */
    public static CellFaceValue fromValue(CellValue value) {
        if (value == CellValue.SAFE) {
            return CellFaceValue.BLANK;
        }

        return CellFaceValue.valueOf(value.name());
    }

    private final String stringValue;

    /**
     * Sole constructor.
     *
     * @param stringValue - the CellFaceValue value
     */
    CellFaceValue(String stringValue) {
        this.stringValue = stringValue;
    }

    /**
     * Test whether the CellFaceValue has a numeric value.
     *
     * @return boolean
     */
    boolean isNumber() {
        return this != CellFaceValue.BLANK
                && this != CellFaceValue.EXPLORED
                && this != CellFaceValue.MARKED
                && this != CellFaceValue.WRONG_MARK
                && this != CellFaceValue.MINE;
    }

    @Override
    public String toString() {
        return this.stringValue;
    }
}
