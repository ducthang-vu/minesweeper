# MINESWEEPER

This is a Java (over-engineered) implementation of Minesweeper, played in the console.

This project is from the **JetBrains Academy** (https://www.jetbrains.com/academy/).

## Build and run

You need Java 17 or later. The Gradle wrapper downloads Gradle itself.

```bash
./gradlew run --quiet --console=plain   # play
./gradlew test                          # run the tests
./gradlew build                         # compile, test and build build/libs/minesweeper.jar
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

## How to play

The game first asks how many mines you want (1 to 80), then shows the 9 × 9 field:

```
 |123456789|
-|---------|
1|.........|
...
9|.........|
-|---------|
```

Each move is a row, a column and a command, separated by spaces:

- `3 5 free` explores the cell on row 3, column 5. The first cell you explore is never a mine. A cell with no
  mines around it opens all its neighbours.
- `3 5 mine` marks the cell as a mine, or removes the mark.

Symbols: `.` unexplored, `/` explored with no mines around it, `1`–`8` explored with that many mines around it, `*`
marked, `X` mine, `#` a mark on a cell without a mine (shown when you lose).

You win when you have explored every cell without a mine, or when you have marked exactly the mines. You lose when
you explore a mine; the field then shows every mine, and every wrong mark as `#`.

## Code

- `src/minesweeper/cell`: a cell, its value and coordinates.
- `src/minesweeper/field`: the field: placing mines, exploring, marking, and the game status.
- `src/minesweeper/game`: the console game, with one command per move.
- `test/`: JUnit 5 tests. `Field` takes a `java.util.Random`, so tests use a seeded one to get the same mines each run.
