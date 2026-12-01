package app;

import controller.GameController;
import events.EventPublisher;
import factory.EasyPuzzleFactory;
import factory.PuzzleFactory;
import factory.PuzzleGenerator;
import factory.RandomCluePlacementStrategy;
import rules.*;
import solver.BacktrackingSolver;
import solver.HintProvider;
import solver.SolverHintProvider;
import solver.SolverStrategy;
import view.GameView;
import view.SudokuSwingUI;

import java.util.List;

public class GameModule {

    public GameView buildApplication() {

        RandomCluePlacementStrategy strategy = new RandomCluePlacementStrategy();

        List<Rule> rules = List.of(
                new RowRule(),
                new ColumnRule(),
                new BoxRule()
        );

        SudokuValidator validator =
                new SudokuValidator(rules);

        SolverStrategy solver =
                new BacktrackingSolver(validator);

        EventPublisher publisher =
                new EventPublisher();

        HintProvider hints =
                new SolverHintProvider(
                        solver,
                        validator
                );

        PuzzleGenerator generator = new PuzzleGenerator((BacktrackingSolver) solver, strategy);

        GameController controller =
                new GameController(
                        generator,
                        validator,
                        solver,
                        hints,
                        publisher
                );

        return new SudokuSwingUI(controller);
    }
}