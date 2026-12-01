package events;

import java.util.List;

import model.Conflict;

/**
 * Listener interface for Sudoku game events.
 * Implementing classes (e.g. the Swing view) will be notified when
 * a cell changes, a conflict appears, or the puzzle is solved.
 */
public interface GameListener {

    /**
     * Called when a cell's value changes.
     *
     * @param row      the row index (0‑8)
     * @param col      the column index (0‑8)
     * @param newValue the new value placed in the cell (EMPTY = 0)
     */
    void onCellChanged(int row, int col, int newValue);

    /**
     * Called when the validator detects one or more conflicts on the board.
     *
     * @param conflicts list of {@link model.Conflict} describing the problem
     */
    void onConflictFound(List<Conflict> conflicts);

    /**
     * Called when the puzzle is successfully solved (all cells filled and valid).
     */
    void onPuzzleSolved();
}