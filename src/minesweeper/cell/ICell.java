package minesweeper.cell;

/**
 * Interface for a single cell of a minesweeper field
 */
public interface ICell {
    /**
     * Get cell coordinates.
     *
     * @return  cell's coordinates (ICoordinates)
     */
    ICoordinates getCoordinates();

    /**
     * Get cell face value (CellFaceValue)
     *
     * @return  cell face value (CellFaceValue)
     */
    CellFaceValue getFaceValue();

    /**
     * Get cell value (CellValue)
     *
     * @return  cell value (CellValue)
     */
    CellValue getValue();

    /**
     * Explores the cell.
     * <p>
     * Done by the player when he reckons the cell do not contain a mine. If cell is indeed a mine, the game ended with
     * the player losing.
     * <p>
     * Action is not allowed if the cell is already been explored. See also {@link #isExplored isExplored} method.
     * Exploring a marked cell removes its mark: an explored cell is never marked.
     *
     * @return  boolean - true if action is performed, false if the action is not allowed.
     */
    boolean explore();

    /**
     * Tests whether the cells has been marked by user as potential mine.
     *
     * @return  boolean
     */
    boolean isMarked();

    /**
     * Tests whether the cell has been already explored by the player.
     *
     * @return  boolean
     */
    boolean isExplored();
    /**
     * Tests whether the cells has value "MINE" (CellValue).
     *
     * @return  boolean
     */
    boolean isMine();

    /**
     * Reveals the cell at the end of a lost game: a mine is explored, so that it shows as a mine, and a mark on a cell
     * without a mine shows as a wrong mark (CellFaceValue WRONG_MARK). Other cells are left as they are.
     */
    void reveal();

    /**
     * Marks/unmarks the cell as potential mine.
     * <p>
     * Cannot mark an explored cell.
     *
     * @return  boolean - if action is allowed and done, otherwise false
     */
    boolean mark();

    /**
     * Adds one adjacent mine to the cell's count (SAFE becomes ONE, ONE becomes TWO, and so on up to EIGHT).
     *
     * @throws  IllegalStateException if the cell is a mine, or its count is already EIGHT.
     */
    void incrementCount();

    /**
     * Turns the cell into a mine.
     *
     * @throws  IllegalStateException if the cell is already a mine.
     */
    void setMine();

}
