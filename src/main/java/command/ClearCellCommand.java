package command;

import events.CellChangedEvent;
import model.Board;

public class ClearCellCommand implements Command {

    private final Board board;
    private final int row;
    private final int col;
    private final int oldValue;

    public ClearCellCommand(
            Board board,
            int row,
            int col
    ) {
        this.board = board;
        this.row = row;
        this.col = col;

        this.oldValue = board.getValue(row, col);
    }

    @Override
    public void execute() {
        board.setValue(
                row,
                col,
                Board.EMPTY
        );
    }

    @Override
    public void undo() {
        board.setValue(
                row,
                col,
                oldValue
        );
    }

    @Override
    public CellChangedEvent getEvent() {

        return new CellChangedEvent(
                row,
                col,
                board.getValue(row, col)
        );
    }
}