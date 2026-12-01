package view;

import controller.GameController;
import events.EventPublisher;
import factory.RandomCluePlacementStrategy;
import factory.PuzzleGenerator;
import org.junit.jupiter.api.Test;
import rules.BoxRule;
import rules.ColumnRule;
import rules.RowRule;
import rules.SudokuValidator;
import solver.BacktrackingSolver;
import solver.HintProvider;
import solver.SolverHintProvider;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SudokuSwingUITest {

    private SudokuValidator createValidator() {
        return new SudokuValidator(
                List.of(
                        new RowRule(),
                        new ColumnRule(),
                        new BoxRule()
                )
        );
    }

    private GameController createController() {

        SudokuValidator validator =
                createValidator();

        BacktrackingSolver solver =
                new BacktrackingSolver(
                        validator
                );

        HintProvider hintProvider =
                new SolverHintProvider(
                        solver,
                        validator
                );

        EventPublisher publisher =
                new EventPublisher();

        PuzzleGenerator generator =
                new PuzzleGenerator(
                        solver,
                        new RandomCluePlacementStrategy()
                );

        return new GameController(
                generator,
                validator,
                solver,
                hintProvider,
                publisher
        );
    }

    @Test
    void testUiCreation() {

        SudokuSwingUI ui =
                new SudokuSwingUI(
                        createController()
                );

        assertNotNull(ui);

        assertEquals(
                "ROC Sudoku",
                ui.getTitle()
        );

        ui.dispose();
    }

    @Test
    void testUiIsNotResizable() {

        SudokuSwingUI ui =
                new SudokuSwingUI(
                        createController()
                );

        assertFalse(
                ui.isResizable()
        );

        ui.dispose();
    }

    @Test
    void testGameViewImplementation() {

        SudokuSwingUI ui =
                new SudokuSwingUI(
                        createController()
                );

        assertTrue(
                ui instanceof GameView
        );

        ui.dispose();
    }
}