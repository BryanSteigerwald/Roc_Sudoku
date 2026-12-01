package events;

public record CellChangedEvent(
        int row,
        int col,
        int value
) implements GameEvent {
}