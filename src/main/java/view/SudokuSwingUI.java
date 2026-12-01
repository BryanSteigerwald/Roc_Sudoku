package view;

import controller.GameController;
import events.*;
import factory.Difficulty;
import model.Board;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionEvent;

public class SudokuSwingUI extends JFrame implements GameView, GameListener {
    private static final int SIZE = 9;

    private final GameController controller;


    private final JTextField[][] cells = new JTextField[SIZE][SIZE];
    private final JLabel statusLabel = new JLabel("Enter numbers to play.");
    private final JComboBox<Difficulty> difficultyBox = new JComboBox<>(Difficulty.values());

    private Board board;
    private boolean[][] givenCells;
    private boolean rendering;

    public SudokuSwingUI(
            GameController controller
    ) {
        this.controller = controller;

        controller.addListener(this);

        setTitle("ROC Sudoku");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(createBoardPanel(), BorderLayout.CENTER);
        add(createControlsPanel(), BorderLayout.SOUTH);

        startNewGame();

        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createBoardPanel() {
        JPanel panel = new JPanel(new GridLayout(SIZE, SIZE));

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                JTextField cell = new JTextField();
                cell.setHorizontalAlignment(JTextField.CENTER);
                cell.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 24));
                cell.setPreferredSize(new Dimension(55, 55));

                int top = row % 3 == 0 ? 3 : 1;
                int left = col % 3 == 0 ? 3 : 1;
                int bottom = row == SIZE - 1 ? 3 : 1;
                int right = col == SIZE - 1 ? 3 : 1;

                cell.setBorder(new MatteBorder(
                        top, left, bottom, right, Color.DARK_GRAY
                ));

                ((AbstractDocument) cell.getDocument())
                        .setDocumentFilter(new SudokuInputFilter());

                final int r = row;
                final int c = col;

                cell.getDocument().addDocumentListener(
                        new javax.swing.event.DocumentListener() {
                            private void updateValue() {

                                if (rendering || givenCells == null
                                        || givenCells[r][c]) {
                                    return;
                                }

                                String text = cell.getText();

                                if (text.isEmpty()) {

                                    controller.clearCell(
                                            r,
                                            c
                                    );
                                }
                                else {

                                    controller.setCellValue(
                                            r,
                                            c,
                                            Integer.parseInt(text)
                                    );
                                }

                                statusLabel.setText("Board updated.");
                            }

                            @Override
                            public void insertUpdate(
                                    javax.swing.event.DocumentEvent event) {
                                updateValue();
                            }

                            @Override
                            public void removeUpdate(
                                    javax.swing.event.DocumentEvent event) {
                                updateValue();
                            }

                            @Override
                            public void changedUpdate(
                                    javax.swing.event.DocumentEvent event) {
                                updateValue();
                            }
                        }
                );

                cells[row][col] = cell;
                panel.add(cell);
            }
        }

        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        return panel;
    }

    private JPanel createControlsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JPanel buttons = new JPanel(new FlowLayout());

        JButton newGameButton = new JButton("New Game");
        JButton checkButton = new JButton("Check Board");
        JButton solveButton = new JButton("Solve");
        JButton hintButton = new JButton("Hint");
        JButton undoButton = new JButton("Undo");
        JButton redoButton = new JButton("Redo");


        newGameButton.addActionListener(this::handleNewGame);
        checkButton.addActionListener(this::handleCheck);
        solveButton.addActionListener(this::handleSolve);
        hintButton.addActionListener(this::handleHint);
        undoButton.addActionListener(this::handleUndo);
        redoButton.addActionListener(this::handleRedo);

        buttons.add(new JLabel("Difficulty:"));

        buttons.add(difficultyBox);
        buttons.add(newGameButton);
        buttons.add(checkButton);
        buttons.add(hintButton);
        buttons.add(solveButton);
        buttons.add(undoButton);
        buttons.add(redoButton);

        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(buttons, BorderLayout.CENTER);
        panel.add(statusLabel, BorderLayout.SOUTH);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        return panel;
    }

    private void startNewGame() {
        controller.newGame();
        board = controller.getBoard();
        int[][] initialValues = board.getValues();

        givenCells = new boolean[SIZE][SIZE];

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                givenCells[row][col] = initialValues[row][col] != Board.EMPTY;
            }
        }

        renderBoard();
        showMessage("New puzzle ready.");
    }

    private void renderBoard() {
        rendering = true;

        try {
            for (int row = 0; row < SIZE; row++) {
                for (int col = 0; col < SIZE; col++) {
                    JTextField cell = cells[row][col];
                    int value = board.getValue(row, col);

                    cell.setText(value == Board.EMPTY
                            ? ""
                            : Integer.toString(value));

                    cell.setEditable(!givenCells[row][col]);

                    if (givenCells[row][col]) {
                        cell.setBackground(new Color(225, 230, 238));
                        cell.setFont(new Font(
                                Font.SANS_SERIF, Font.BOLD, 24
                        ));
                    } else {
                        cell.setBackground(Color.WHITE);
                        cell.setFont(new Font(
                                Font.SANS_SERIF, Font.PLAIN, 24
                        ));
                    }
                }
            }
        } finally {
            rendering = false;
        }
    }

    private void handleNewGame(
            ActionEvent event
    ) {

        controller.setDifficulty(

                (Difficulty)
                        difficultyBox.getSelectedItem()
        );

        startNewGame();
    }
    private void handleCheck(ActionEvent event) {
        if (!controller.isBoardValid()) {
            showMessage("Conflicts found. Check your numbers.");
        } else if (!controller.isSolved()) {
            showMessage("No conflicts so far. Keep going!");
        } else {
            showMessage("Congratulations! Sudoku solved!");
        }
    }

    private void handleSolve(ActionEvent event) {
        if (controller.solvePuzzle()) {
            showMessage("Puzzle solved!");
        } else {
            showMessage("This puzzle could not be solved.");
        }
    }

    private void handleHint(ActionEvent event) {

        controller.getHint().ifPresentOrElse(
                hint -> {

                    controller.setCellValue(
                            hint.position().row(),
                            hint.position().col(),
                            hint.value()
                    );

                    showMessage(
                            "Hint applied."
                    );
                },

                () -> showMessage(
                        "No hint available."
                )
        );
    }

    private void handleUndo(ActionEvent event) {

        if (controller.undo()) {

            showMessage(
                    "Move undone."
            );
        }
        else {

            showMessage(
                    "Nothing to undo."
            );
        }
    }

    private void handleRedo(ActionEvent event) {

        if (controller.redo()) {

            showMessage(
                    "Move redone."
            );
        }
        else {

            showMessage(
                    "Nothing to redo."
            );
        }
    }

    @Override
    public void onEvent(GameEvent event) {

        if (event instanceof CellChangedEvent
                || event instanceof BoardChangedEvent) {
            // Attempt to mutate in notification so wanted invoke later
            SwingUtilities.invokeLater(this::refresh);
        }

        if (event instanceof PuzzleSolvedEvent) {

            SwingUtilities.invokeLater(
                    () -> showMessage("Puzzle solved!")
            );
        }
    }

    private static class SudokuInputFilter extends DocumentFilter {
        @Override
        public void insertString(
                FilterBypass bypass,
                int offset,
                String string,
                AttributeSet attributes
        ) throws BadLocationException {
            replace(bypass, offset, 0, string, attributes);
        }

        @Override
        public void replace(
                FilterBypass bypass,
                int offset,
                int length,
                String text,
                AttributeSet attributes
        ) throws BadLocationException {
            String current = bypass.getDocument().getText(
                    0, bypass.getDocument().getLength()
            );

            String replacement = text == null ? "" : text;
            String updated = current.substring(0, offset)
                    + replacement
                    + current.substring(offset + length);

            if (updated.isEmpty()
                    || updated.matches("[1-9]")) {
                bypass.replace(offset, length, replacement, attributes);
            }
        }
    }

    @Override
    public void display() {
        setVisible(true);
    }

    @Override
    public void refresh() {
        renderBoard();
    }

    @Override
    public void showMessage(String message) {
        statusLabel.setText(message);
    }
}