package command;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import model.Board;
import rules.SudokuValidator;
import events.EventPublisher;

class GameControllerTest {

    @Test
    void testUndoRedoSequence() {
        EventPublisher publisher = new EventPublisher();
        GameController controller = new GameController(publisher);
        Board board = new Board();
        SudokuValidator validator = new SudokuValidator();

        PlaceNumberCommand cmd1 = new PlaceNumberCommand(0, 0, 3, board, validator, publisher);
        PlaceNumberCommand cmd2 = new PlaceNumberCommand(0, 1, 4, board, validator, publisher);

        controller.execute(cmd1);
        assertEquals(3, board.getValue(0, 0));

        controller.execute(cmd2);
        assertEquals(4, board.getValue(0, 1));

        // undo the second move
        controller.undo();
        assertEquals(3, board.getValue(0, 0));
        assertEquals(0, board.getValue(0, 1));

        // redo the second move
        controller.redo();
        assertEquals(4, board.getValue(0, 1));
    }

    @Test
    void testUndoWhenEmpty() {
        EventPublisher publisher = new EventPublisher();
        GameController controller = new GameController(publisher);
        // nothing to undo – should not throw
        controller.undo();
        assertTrue(true);
    }

    @Test
    void testRedoWhenEmpty() {
        EventPublisher publisher = new EventPublisher();
        GameController controller = new GameController(publisher);
        // nothing to redo – should not throw
        controller.redo();
        assertTrue(true);
    }
}