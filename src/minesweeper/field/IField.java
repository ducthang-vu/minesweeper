package minesweeper.field;

import minesweeper.cell.ICoordinates;

/**
 * Interface for a game field for minesweeper.
 */
public interface IField {
    /**
     * Explore a cell of the field.
     *
     * Action not allowed on a marked cell: it must be unmarked first.
     * @param   coordinates - the coordinates of cell to explore.
     * @return  boolean - true if selected cell is explored, false if action was not valid (already explored or
     *          marked).
     */
    boolean explore(ICoordinates coordinates);

    /**
     * Get the field status, representing the game status.
     * @see {@link FieldStatus}
     *
     * @return - FieldStatus
     */
    FieldStatus getFieldStatus();

    /**
     * Mark an unmarked cell, or unmark a marked one.
     *
     * Action not allowed on an explored cell.
     * @param   coordinates - cell coordinates
     * @return  boolean - true if action performed, false is action was not allowed.
     * @throws  IllegalArgumentException if coordinates are not valid
     */
    boolean toggleMarkedCell(ICoordinates coordinates);

    /**
     * Reveal all the mines of the field, so that each of them shows as a mine. Used when the game is lost.
     */
    void revealMines();
}
