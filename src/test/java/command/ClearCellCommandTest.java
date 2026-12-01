package command;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import model.Board;
import rules.SudokuValidator;
import events.EventPublisher;

class ClearCellCommandTest {

    @Test
    void testExecuteAndUndo() {
        Board board = new Board();
        SudokuValidator validator = new SudokuValidator();
        EventPublisher publisher = new EventPublisher();
        // first place a number so there is something to clear
        PlaceNumberCommand place = new PlaceNumberCommand(1, 1, 7, board, validator, publisher);
        place.execute();
        assertEquals(7, board.getValue(1, 1));

        // now clear the cell
        ClearCellCommand clear = new ClearCellCommand(1, 1, board, validator, publisher);
        clear.execute();
        assertEquals(Board.EMPTY, board.getValue(1, 1));

        // undo restores the previous value
        clear.undo();
        assertEquals(7, board.getValue(1, 1));
    }
}