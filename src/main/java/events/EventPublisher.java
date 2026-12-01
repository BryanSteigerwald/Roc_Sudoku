package events;

import command.Command;
import model.Conflict;
import java.util.ArrayList;
import java.util.List;

/**
 * Very small event publisher that maintains a list of {@link GameListener}s.
 * When any of the fire* methods is called, all registered listeners are notified.
 */
public class EventPublisher {

    List<GameListener> listeners = new ArrayList<>();

    /**
     * Register a listener that will receive events.
     *
     * @param listener the listener to add
     */
    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    /**
     * Remove a previously registered listener.
     *
     * @param listener the listener to remove
     */
    public void removeListener(GameListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notify all registered listeners that a cell value has changed.
     *
     * @param row    row index (0‑8)
     * @param col    column index (0‑8)
     * @param newValue the new value placed in the cell (EMPTY = 0)
     */
    public void fireCellChanged(int row, int col, int newValue) {
        for (GameListener listener : listeners) {
            listener.onCellChanged(row, col, newValue);
        }
    }

    /**
     * Notify all registered listeners that a conflict has been detected.
     *
     * @param conflicts list of {@link Conflict} objects describing the clash
     */
    public void fireConflictFound(List<Conflict> conflicts) {
        for (GameListener listener : listeners) {
            listener.onConflictFound(conflicts);
        }
    }

    /**
     * Notify all registered listeners that the puzzle has been solved.
     */
    public void firePuzzleSolved() {
        for (GameListener listener : listeners) {
            listener.onPuzzleSolved();
        }
    }
}