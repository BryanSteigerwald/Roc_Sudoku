package controller;

import org.junit.jupiter.api.Test;


import controller.GameController;
import events.EventPublisher;
import factory.RandomCluePlacementStrategy;
import factory.PuzzleGenerator;
import solver.HintProvider;
import solver.SolverHintProvider;
import model.Board;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameControllerTest {
    @Test
    void testPlaceClearAndSolvePuzzle() {

        GameController controller =
                createController();

        Board board =
                controller.getBoard();

        int row = -1;
        int col = -1;

        // find a non-given cell
        outer:
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {

                if (!board.isGiven(r, c)) {
                    row = r;
                    col = c;
                    break outer;
                }
            }
        }

        assertTrue(row >= 0);
        assertTrue(col >= 0);

        // place a value
        assertTrue(
                controller.setCellValue(
                        row,
                        col,
                        1
                )
        );

        assertEquals(
                1,
                board.getValue(
                        row,
                        col
                )
        );

        // clear the value
        assertTrue(
                controller.clearCell(
                        row,
                        col
                )
        );

        assertEquals(
                Board.EMPTY,
                board.getValue(
                        row,
                        col
                )
        );

        // solve the puzzle
        assertTrue(
                controller.solvePuzzle()
        );

        assertTrue(
                board.isFull()
        );

        assertTrue(
                controller.isSolved()
        );
    }

    private GameController createController() {

        rules.SudokuValidator validator =
                createValidator();

        solver.BacktrackingSolver solver =
                new solver.BacktrackingSolver(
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

    private rules.SudokuValidator createValidator() {
        return new rules.SudokuValidator(
                List.of(
                        new rules.RowRule(),
                        new rules.ColumnRule(),
                        new rules.BoxRule()
                )
        );
    }
}
