package minesweeper.game;

/**
 * Interface for command objects, implementing the command pattern.
 */
public interface Command {
    /**
     * Execute command.
     *
     * @return - true if the command was executed correctly, false otherwise.
     */
    boolean execute();
}
