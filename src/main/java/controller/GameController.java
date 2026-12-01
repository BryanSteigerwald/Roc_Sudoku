package controller;

import events.*;
import factory.PuzzleFactory;
import factory.Difficulty;
import factory.PuzzleGenerator;
import model.Board;
import rules.SudokuValidator;
import solver.Hint;
import solver.HintProvider;
import solver.SolverStrategy;

import command.Command;
import command.PlaceNumberCommand;
import command.ClearCellCommand;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

public class GameController {

    private final PuzzleGenerator generator;
    private final SudokuValidator validator;
    private final SolverStrategy solver;
    private final HintProvider hintProvider;
    private final EventPublisher publisher;
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    private Difficulty difficulty = Difficulty.EASY;

    private Board board;

    public GameController(
            PuzzleGenerator generator,
            SudokuValidator validator,
            SolverStrategy solver,
            HintProvider hintProvider,
            EventPublisher publisher
    ) {
        if (generator == null
                || validator == null
                || solver == null
                || hintProvider == null
                || publisher == null) {
            throw new IllegalArgumentException(
                    "Controller dependencies cannot be null."
            );
        }

        this.generator = generator;
        this.validator = validator;
        this.solver = solver;
        this.hintProvider = hintProvider;
        this.publisher = publisher;

        newGame();
    }

    public void newGame() {

        board = generator.generate(difficulty);

        undoStack.clear();
        redoStack.clear();
    }

    public Board getBoard() {
        return board;
    }

    public boolean setCellValue(
            int row,
            int col,
            int value
    ) {

        if (board.isGiven(row, col)) {
            return false;
        }

        Command command =
                new PlaceNumberCommand(
                        board,
                        row,
                        col,
                        value
                );

        command.execute();

        publisher.publish(
                command.getEvent()
        );

        if (isSolved()) {
            publisher.publish(
                    new PuzzleSolvedEvent()
            );
        }

        undoStack.push(command);

        redoStack.clear();

        return true;
    }

    public boolean clearCell(
            int row,
            int col
    ) {

        if (board.isGiven(row, col)) {
            return false;
        }

        Command command =
                new ClearCellCommand(
                        board,
                        row,
                        col
                );

        command.execute();

        publisher.publish(
                command.getEvent()
        );


        undoStack.push(command);

        redoStack.clear();

        return true;
    }

    public boolean undo() {

        if (undoStack.isEmpty()) {
            return false;
        }

        Command command = undoStack.pop();

        command.undo();

        publisher.publish(
                command.getEvent()
        );

        redoStack.push(command);

        return true;
    }

    public boolean redo() {

        if (redoStack.isEmpty()) {
            return false;
        }

        Command command = redoStack.pop();

        command.execute();

        publisher.publish(
                command.getEvent()
        );

        undoStack.push(command);

        return true;
    }

    public boolean isBoardValid() {
        return validator.isValidBoard(board);
    }

    public boolean isSolved() {
        return board.isFull()
                && validator.isValidBoard(board);
    }

    public boolean solvePuzzle() {

        boolean solved = solver.solve(board);

        if (solved) {

            publisher.publish(
                    new BoardChangedEvent()
            );

            publisher.publish(
                    new PuzzleSolvedEvent()
            );
        }

        return solved;
    }

    public Optional<Hint> getHint() {
        return hintProvider.getHint(board);
    }

    public void addListener(
            GameListener listener
    ) {
        publisher.subscribe(listener);
    }

    public void setDifficulty(
            Difficulty difficulty
    ) {
        this.difficulty = difficulty;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }
}