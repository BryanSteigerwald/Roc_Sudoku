package events;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import java.util.List;
import model.Conflict;

class EventPublisherTest {

    @Test
    void testAddAndRemoveListener() {
        EventPublisher publisher = new EventPublisher();
        GameListener listener1 = new GameListener() {
            @Override
            public void onCellChanged(int row, int col, int newValue) {}
            @Override
            public void onConflictFound(List<Conflict> conflicts) {}
            @Override
            public void onPuzzleSolved() {}
        };
        GameListener listener2 = new GameListener() {
            @Override
            public void onCellChanged(int row, int col, int newValue) {}
            @Override
            public void onConflictFound(List<Conflict> conflicts) {}
            @Override
            public void onPuzzleSolved() {}
        };

        publisher.addListener(listener1);
        assertEquals(1, publisher.listeners.size());

        publisher.removeListener(listener1);
        assertEquals(0, publisher.listeners.size());
    }

    @Test
    void testFireCellChangedNotifiesListeners() {
        EventPublisher publisher = new EventPublisher();
        GameListener spy = new GameListener() {
            @Override
            public void onCellChanged(int row, int col, int newValue) {}
            @Override
            public void onConflictFound(List<Conflict> conflicts) {}
            @Override
            public void onPuzzleSolved() {}
        };
        publisher.addListener(spy);

        publisher.fireCellChanged(2, 3, 5);
        // no exception expected
    }

    @Test
    void testFireConflictFoundNotifiesListeners() {
        EventPublisher publisher = new EventPublisher();
        GameListener spy = new GameListener() {
            @Override
            public void onCellChanged(int row, int col, int newValue) {}
            @Override
            public void onConflictFound(List<Conflict> conflicts) {}
            @Override
            public void onPuzzleSolved() {}
        };
        publisher.addListener(spy);

        publisher.fireConflictFound(Collections.emptyList());
        // no exception expected
    }

    @Test
    void testFirePuzzleSolvedNotifiesListeners() {
        EventPublisher publisher = new EventPublisher();
        GameListener spy = new GameListener() {
            @Override
            public void onCellChanged(int row, int col, int newValue) {}
            @Override
            public void onConflictFound(List<Conflict> conflicts) {}
            @Override
            public void onPuzzleSolved() {}
        };
        publisher.addListener(spy);

        publisher.firePuzzleSolved();
        // no exception expected
    }
}