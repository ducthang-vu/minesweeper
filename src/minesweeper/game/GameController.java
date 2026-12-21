package minesweeper.game;

import minesweeper.cell.Coordinates;
import minesweeper.cell.ICoordinates;
import minesweeper.field.Field;
import minesweeper.field.FieldStatus;
import minesweeper.field.IField;

import java.util.Scanner;

public class GameController implements Runnable {

    private IField field;
    IInvoker invoker = new CommandInvoker();
    private final Scanner scanner = new Scanner(System.in);

    private void makePlayerMove() {
        while (true) {
            System.out.println("Set/unset mines marks or claim a cell as free: ");
            String commandString = scanner.nextLine().trim();
            String[] commandStrings = commandString.split("\\s+");
            if (commandStrings.length != 3) {
                System.out.println("Invalid input: enter a row, a column and \"free\" or \"mine\", e.g. 3 5 free");
                continue;
            }
            String type = commandStrings[2];
            if (!type.equals("free") && !type.equals("mine")) {
                System.out.println("Invalid command: use \"free\" or \"mine\"");
                continue;
            }

            ICoordinates coordinates;
            try {
                coordinates = new Coordinates(commandString);
            } catch (NumberFormatException e) {
                System.out.println("Invalid coordinates: row and column must be numbers");
                continue;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                continue;
            }

            Command command = type.equals("free")
                    ? new Explore(field, coordinates)
                    : new ToggleMarkedCell(field, coordinates);

            invoker.setCommand(command);
            invoker.execute();
            boolean result = invoker.isSuccess();
            if (result) {
                break;
            }
            System.out.println(type.equals("free")
                    ? "This cell cannot be explored (already explored or marked)!"
                    : "This cell is already explored!");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void run() {
        while (field == null) {
            System.out.println("How many mines do you want on the field?");
            int numberOfMines;
            try {
                numberOfMines = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid number, please enter a whole number of mines.");
                continue;
            }

            try {
                field = new Field(numberOfMines);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        System.out.println(field);

        FieldStatus gameStatus = FieldStatus.PENDING;
        while (gameStatus == FieldStatus.PENDING) {
            makePlayerMove();
            gameStatus = field.getFieldStatus();
            if (gameStatus == FieldStatus.LOSS) {
                field.revealMines();
            }
            System.out.println(field);
        }

        if (gameStatus == FieldStatus.LOSS) {
            System.out.println("You stepped on a mine and failed!");
        } else {
            System.out.println("Congratulations! You found all the mines!");
        }
    }

}
