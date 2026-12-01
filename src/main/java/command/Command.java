package command;

import events.CellChangedEvent;

public interface Command {

    void execute();

    void undo();

    CellChangedEvent getEvent();
}