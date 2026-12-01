package command;

import model.Board;
import model.Conflict;
import rules.SudokuValidator;

import java.util.ArrayList;
import java.util.List;
import events.EventPublisher;

/**
 * A command that clears a cell (sets it back to EMPTY).
 * When executed, the previous value is saved and the cell is cleared.
 * Undo restores the previous value.
 */
public class ClearCellCommand implements Command {

    private final int row;
    private final int col;
    private final Board board;
    private final SudokuValidator validator;
    private final EventPublisher publisher;

    private int oldValue;

    /**
     * @param row      row index (0‑8)
     * @param col      column index (0‑8)
     * @param board            the game board
     * @param validator        validator for Sudoku rules
     * @param publisher        event publisher for undo/redo support
     */
    public ClearCellCommand(int row, int col,
                            Board board, SudokuValidator validator,
                            EventPublisher publisher) {
        this.row = row;
        this.col = col;
        this.board = board;
        this.validator = validator;
        this.publisher = publisher;
    }

    @Override
    public void execute() {
        oldValue = board.getValue(row, col);
        board.setValue(row, col, Board.EMPTY);
        if (validator.isValidBoard(board)) {
            publisher.fireCellChanged(row, col, Board.EMPTY);
        } else {
            // If clearing broke validity (should not happen normally), revert
            board.setValue(row, col, oldValue);
            List<Conflict> conflicts = new ArrayList<>();
            publisher.fireConflictFound(conflicts);
        }
    }

    @Override
    public void undo() {
        board.setValue(row, col, oldValue);
        publisher.fireCellChanged(row, col, oldValue);
    }
}