package minesweeper.field;

import minesweeper.cell.*;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;


/**
 * Class representing a minesweeper game field.
 */
public class Field implements IField {
    /**
     * Dimension of the field (square shape), that of the coordinate system.
     */
    private static final int side = Coordinates.SIDE;

    /**
     * The cells of the field, to be accessed by lineal value of corresponding coordinates.
     */
    private final ICell[] cells = new Cell[side * side];

    /**
     * Lineal values of the cells coordinates which contain mines.
     */
    private int[] indexOfMines;

    /**
     * Total number of mines in the field.
     */
    private final int numberOfMines;

    /**
     * Source of randomness used to place the mines.
     */
    private final Random random;

    /**
     * Flag value: true if the player has not yet interacted with the field.
     */
    private boolean pristine = true;

    {
        for (int i = 0; i < side * side; i++) {
            ICoordinates coordinates = new Coordinates(i);
            cells[i] = new Cell(coordinates);
        }
    }

    /**
     * Create a field whose mines are placed using a new, unseeded {@link Random}.
     *
     * @param   numberOfMines - number of mines for the field
     * @throws  IllegalArgumentException if numberOfMines is not between 1 and the number of cells minus one (the
     *          first explored cell is always kept without mines).
     */
    public Field(int numberOfMines) {
        this(numberOfMines, new Random());
    }

    /**
     * Create a field whose mines are placed using the given {@link Random}. Two fields built with the same number of
     * mines, equally seeded Randoms and the same first exploration have the same mines.
     *
     * @param   numberOfMines - number of mines for the field
     * @param   random        - source of randomness used to place the mines
     * @throws  IllegalArgumentException if numberOfMines is not between 1 and the number of cells minus one (the
     *          first explored cell is always kept without mines).
     * @throws  NullPointerException if random is null.
     */
    public Field(int numberOfMines, Random random) {
        int maxMines = side * side - 1;
        if (numberOfMines < 1 || numberOfMines > maxMines) {
            throw new IllegalArgumentException("The number of mines must be between 1 and " + maxMines);
        }
        this.numberOfMines = numberOfMines;
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Given a cell with mines, update CellValue of surrounding cells, by adding 1 to numeric value.
     * <p>
     * For example if the cell (1, 1) is given, and the cell (1, 0) is of value 4, it shall be updated to 5.
     *
     * @param number - the lineal value of coordinates
     */
    private void updateCellNumber(int number) {
        ICell cell = cells[number];
        if (!cell.isMine()) {
            CellValue newValue = cell.getValue().getNext();
            cell.setValue(newValue);
        }
    }

    /**
     * Place field mines. The total number of mines is {@link #numberOfMines}. This function accept a coordinate that
     * shall be kept without mines.
     *
     * @param      safeCoordinates - coordinates (ICoordinates) of cell that must be left without mines.
     * @throws     IllegalStateException if field is not pristine. This function should only be called before the any
     *             cell has been explored.
     */
    private void placeMines(ICoordinates safeCoordinates) {
        if (!pristine) {
            throw new IllegalStateException("Cannot place mines when field is no longer pristine");
        }

        indexOfMines = random
                .ints(0, side * side)
                .filter(x -> safeCoordinates.getLineal() != x)
                .distinct()
                .limit(numberOfMines)
                .sorted()
                .toArray();

        for (int index : indexOfMines) {
            List<Integer> toUpdate = Coordinates.getSurrounding(index);
            for (Integer i : toUpdate) {
                updateCellNumber(i);
            }
            cells[index].setValue(CellValue.MINE);
        }
    }

    @Override
    public String toString() {
        String newLine = System.getProperty("line.separator");

        StringBuilder columnNumbers = new StringBuilder();
        for (int j = 0; j < side; j++) {
            columnNumbers.append(j + 1);
        }
        String border = "-|" + "-".repeat(side) + "|";

        StringBuilder stringBuilder = new StringBuilder();

        // header
        stringBuilder.append(" |")
                .append(columnNumbers)
                .append("|")
                .append(newLine)
                .append(border)
                .append(newLine);

        // body
        for (int i = 0; i < side; i++) {
            stringBuilder.append(i + 1).append("|");
            for (int j = 0; j < side; j++) {
                int index = i * side + j;
                stringBuilder.append(cells[index]);

            }
            stringBuilder.append("|")
                    .append(newLine);
        }

        // footer
        stringBuilder.append(border);

        return stringBuilder.toString();
    }

    /**
     * {@inheritDoc}
     *
     * Marking does not place mines: they are placed on the first exploration only.
     */
    @Override
    public boolean toggleMarkedCell(ICoordinates coordinates) {
        return getCell(coordinates).mark();
    }

    /**
     * Given a coordinates (ICoordinates) return corresponding field cell.
     *
     * @param   coordinates - the coordinate of cell to be fetched.
     * @return  ICell - the corresponding cell.
     */
    private ICell getCell(ICoordinates coordinates) {
        return cells[coordinates.getLineal()];
    }

    /**
     * Explore given cell. If the cell is safe (it is not a mine and no adjacent cell is a mine), calls itself with
     * each of the adjacent cells.
     *
     * @param   coordinates - the coordinates (ICoordinates) of the cell to be explored
     * @param   first       - whether the cell to be explored was chosen by player, and not explored automatically.
     * @return  boolean - the result of first exploration: true if action is performed, false if the action is not
     *          allowed, because cell already explored or marked.
     */
    private boolean exploreWithSurrounding(ICoordinates coordinates, boolean first) {
        List<Integer> toUpdate = Coordinates.getSurrounding(coordinates);
        ICell currentCell = getCell(coordinates);
        boolean isSafe = currentCell.getValue() == CellValue.SAFE;
        boolean result = false;
        if (!currentCell.isMarked() && (first || (!currentCell.isMine() && !currentCell.isExplored()))) {
            result = currentCell.explore();
            if (isSafe) {
                toUpdate.forEach(lineal -> exploreWithSurrounding(new Coordinates(lineal), false));
            }
        }
        if (!first && currentCell.isMarked() && !currentCell.isMine()) {
            currentCell.mark();
            currentCell.explore();
            if (isSafe) {
                toUpdate.forEach(lineal -> exploreWithSurrounding(new Coordinates(lineal), false));
            }
        }
        return result;
    }

    /**
     * {@inheritDoc}
     *
     * If the player explore for the first time, place mines into the field, but the first cell explored cannot be a
     * mine.
     */
    @Override
    public boolean explore(ICoordinates coordinates) {
        if (getCell(coordinates).isMarked()) {
            return false;
        }
        if (pristine) {
            placeMines(coordinates);
        }
        pristine = false;
        return exploreWithSurrounding(coordinates, true);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public FieldStatus getFieldStatus() {
        // Mines are placed on the first exploration: until then the game continue
        if (pristine) {
            return FieldStatus.PENDING;
        }

        // If at least one discovered field is MINE, player lost
        boolean oneIsMine = Arrays.stream(cells).anyMatch(cell -> cell.getFaceValue() == CellFaceValue.MINE);
        if (oneIsMine) {
            return FieldStatus.LOSS;
        }

        // If all and only the real mine are marked by the player, he won
        int markedTotal = Arrays.stream(cells).mapToInt(a -> a.getFaceValue() == CellFaceValue.MARKED ? 1 : 0).sum();
        boolean allMinesMarked = Arrays.stream(indexOfMines).allMatch(x -> cells[x].isMarked());
        if (markedTotal == numberOfMines && allMinesMarked) {
            return FieldStatus.WIN;
        }

        // If every cell without a mine is explored, player won
        boolean allSafeExplored = Arrays.stream(cells).allMatch(cell -> cell.isMine() || cell.isExplored());
        if (allSafeExplored) {
            return FieldStatus.WIN;
        }

        // the game continue
        return FieldStatus.PENDING;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void revealMines() {
        for (int index : indexOfMines) {
            cells[index].explore();
        }
    }

}
