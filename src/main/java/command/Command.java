package command;

/**
 * The Command interface for undoable actions in the Sudoku game.
 * Each command must implement execute() and undo().
 */
public interface Command {
    void execute();
    void undo();
}