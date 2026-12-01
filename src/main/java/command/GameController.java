package command;

import model.Board;
import model.Conflict;
import events.EventPublisher;

import java.util.Stack;
import java.util.List;

/**
 * Simple controller that maintains undo/redo stacks for {@link Command} objects.
 * Commands are executed via {@link #execute(Command)},
 * undone with {@link #undo()}, and redone with {@link #redo()}.
 */
public class GameController {

    private final Stack<Command> undoStack = new Stack<>();
    private final Stack<Command> redoStack = new Stack<>();
    private final EventPublisher publisher;

    /**
     * @param publisher the event publisher used to fire cell‑changed / conflict events
     */
    public GameController(EventPublisher publisher) {
        this.publisher = publisher;
    }

    /**
     * Execute a command. After execution the command is pushed onto the undo stack
     * and the redo stack is cleared.
     *
     * @param cmd the command to execute
     */
    public void execute(Command cmd) {
        cmd.execute();
        undoStack.push(cmd);
        redoStack.clear();
        // Optionally fire a generic "move executed" event – here we rely on the
        // command’s own event firing.
    }

    /**
     * Undo the most recent executed command.
     * If there is nothing to undo, this method does nothing.
     */
    public void undo() {
        if (undoStack.isEmpty()) {
            return;
        }
        Command cmd = undoStack.pop();
        cmd.undo();
        redoStack.push(cmd);
    }

    /**
     * Redo the most recently undone command.
     * If there is nothing to redo, this method does nothing.
     */
    public void redo() {
        if (redoStack.isEmpty()) {
            return;
        }
        Command cmd = redoStack.pop();
        cmd.execute();
        undoStack.push(cmd);
    }

    /**
     * Return an unmodifiable list of conflicts from the last undo/redo operation,
     * or null if none are available.
     *
     * @return list of conflicts or null
     */
    public List<Conflict> getLastConflicts() {
        // For simplicity we return an empty list; a full implementation could
        // store the conflicts alongside the command.
        return java.util.Collections.emptyList();
    }
}