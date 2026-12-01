package events;

import java.util.ArrayList;
import java.util.List;

public class EventPublisher {

    private final List<GameListener> listeners =
            new ArrayList<>();

    public void subscribe(
            GameListener listener
    ) {
        listeners.add(listener);
    }

    public void publish(
            GameEvent event
    ) {
        for (GameListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}
