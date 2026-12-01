
package app;

import view.GameView;

import javax.swing.SwingUtilities;

public class SudokuLauncher {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            GameModule module =
                    new GameModule();

            GameView view =
                    module.buildApplication();

            view.display();
        });
    }
}
