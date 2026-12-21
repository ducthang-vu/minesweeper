package minesweeper.game;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plays whole games through standard input and output. With 80 mines the first explored cell is the only safe one, so
 * these games are deterministic whatever the mines' positions.
 */
class GameControllerTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @BeforeEach
    void captureOutput() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restore() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    /**
     * Runs a game on the given input lines; returns its output. Input that ends before the game does makes the game
     * throw {@link NoSuchElementException}, which is caught here.
     */
    private String play(String... lines) {
        String input = String.join("\n", lines) + "\n";
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        try {
            new GameController().run();
        } catch (NoSuchElementException e) {
            // input ended while the game was still running
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void exploringTheOnlySafeCellWins() {
        String output = play("80", "5 5 free");

        assertTrue(output.contains("5|....8....|"));
        assertTrue(output.endsWith("Congratulations! You found all the mines!" + System.lineSeparator()));
    }

    @Test
    void asksAgainForAnInvalidMineCount() {
        String output = play("abc", "0", "81", "80", "5 5 free");

        assertTrue(output.contains("Invalid number, please enter a whole number of mines."));
        assertEquals(2, count(output, "The number of mines must be between 1 and 80"));
        assertEquals(4, count(output, "How many mines do you want on the field?"));
        assertTrue(output.contains("Congratulations!"));
    }

    @Test
    void asksAgainForAnInvalidMove() {
        String output = play("80", "1 10 free", "0 5 free", "a b free", "1 1", "", "1 1 foo", "  5  5   free ");

        assertEquals(2, count(output, "Coordinates must be between 1 and 9."));
        assertTrue(output.contains("Invalid coordinates: row and column must be numbers"));
        assertEquals(2, count(output, "Invalid input: enter a row, a column and \"free\" or \"mine\", e.g. 3 5 free"));
        assertTrue(output.contains("Invalid command: use \"free\" or \"mine\""));
        assertTrue(output.contains("Congratulations!"));
    }

    @Test
    void refusesToExploreAMarkedCell() {
        String output = play("80", "5 5 mine", "5 5 free", "5 5 mine", "5 5 free");

        assertTrue(output.contains("5|....*....|"));
        assertEquals(1, count(output, "This cell cannot be explored (already explored or marked)!"));
        assertTrue(output.contains("Congratulations!"));
    }

    @Test
    void refusesToMarkOrExploreAnExploredCell() {
        // 79 mines: after the first free one safe cell is left, so the game goes on
        String output = play("79", "5 5 free", "5 5 mine", "5 5 free");

        assertTrue(output.contains("This cell is already explored!"));
        assertTrue(output.contains("This cell cannot be explored (already explored or marked)!"));
        assertFalse(output.contains("Congratulations!"));
        assertFalse(output.contains("You stepped on a mine"));
    }

    private static int count(String text, String part) {
        int count = 0;
        for (int i = text.indexOf(part); i >= 0; i = text.indexOf(part, i + part.length())) {
            count++;
        }
        return count;
    }
}
