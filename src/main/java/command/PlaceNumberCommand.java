package command;

import events.CellChangedEvent;
import model.Board;

public class PlaceNumberCommand implements Command {

    private final Board board;
    private final int row;
    private final int col;
    private final int newValue;
    private final int oldValue;

    public PlaceNumberCommand(
            Board board,
            int row,
            int col,
            int newValue
    ) {
        this.board = board;
        this.row = row;
        this.col = col;
        this.newValue = newValue;

        this.oldValue = board.getValue(row, col);
    }

    @Override
    public void execute() {
        board.setValue(row, col, newValue);
    }

    @Override
    public void undo() {
        board.setValue(row, col, oldValue);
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