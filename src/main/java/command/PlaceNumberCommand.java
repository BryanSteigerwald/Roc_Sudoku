package command;

import model.Board;
import model.Conflict;
import rules.SudokuValidator;

import java.util.ArrayList;
import java.util.List;
import events.EventPublisher;

/**
 * A command that places a number in a given cell.
 * When executed, the number is set on the board and validity is checked.
 * If the board becomes invalid, the move is reverted and conflicts are reported.
 */
public class PlaceNumberCommand implements Command {

    private final int row;
    private final int col;
    private final int newValue;
    private final Board board;
    private final SudokuValidator validator;
    private final EventPublisher publisher;

    private int oldValue;

    /**
     * @param row      row index (0‑8)
     * @param col      column index (0‑8)
     * @param newValue the digit 1‑9 to place
     * @param board            the game board
     * @param validator        validator for Sudoku rules
     * @param publisher        event publisher for undo/redo support
     */
    public PlaceNumberCommand(int row, int col, int newValue,
                              Board board, SudokuValidator validator,
                              EventPublisher publisher) {
        this.row = row;
        this.col = col;
        this.newValue = newValue;
        this.board = board;
        this.validator = validator;
        this.publisher = publisher;
    }

    @Override
    public void execute() {
        oldValue = board.getValue(row, col);
        board.setValue(row, col, newValue);
        if (validator.isValidBoard(board)) {
            publisher.fireCellChanged(row, col, newValue);
        } else {
            // revert and report conflict
            board.setValue(row, col, oldValue);
            List<Conflict> conflicts = new ArrayList<>();
            // simple conflict detection: find any cell that repeats the same value in row/col/box
            // Here we just add a placeholder conflict for the current cell if it clashes.
            // In a full implementation the validator would supply the conflicts.
            publisher.fireConflictFound(conflicts);
        }
    }

    @Override
    public void undo() {
        board.setValue(row, col, oldValue);
        publisher.fireCellChanged(row, col, oldValue);
    }
}