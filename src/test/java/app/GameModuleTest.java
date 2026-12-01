package app;

import org.junit.jupiter.api.Test;
import view.GameView;

import static org.junit.jupiter.api.Assertions.*;

class GameModuleTest {

    @Test
    void buildsApplication() {

        GameModule module =
                new GameModule();

        GameView view =
                module.buildApplication();

        assertNotNull(view);
    }
}