package command;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import model.Board;
import rules.SudokuValidator;
import events.EventPublisher;

class PlaceNumberCommandTest {

    @Test
    void testExecuteAndUndo() {
        Board board = new Board();
        SudokuValidator validator = new SudokuValidator();
        EventPublisher publisher = new EventPublisher();
        PlaceNumberCommand cmd = new PlaceNumberCommand(0, 0, 5, board, validator, publisher);

        // cell starts empty
        assertEquals(0, board.getValue(0, 0));

        // execute places a 5
        cmd.execute();
        assertEquals(5, board.getValue(0, 0));

        // undo restores the previous value (0)
        cmd.undo();
        assertEquals(0, board.getValue(0, 0));
    }
}