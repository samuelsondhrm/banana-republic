package org.bananarepublic.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.bananarepublic.view.SceneRouter;

/**
 * Controller for the MainMenu sub-screen.
 * Routes action events to the SceneRouter singleton and handles application
 * exit.
 */
public class MainMenuController {

    @FXML
    private Button newGameBtn;

    @FXML
    private Button loadGameBtn;

    @FXML
    private Button managePluginsBtn;

    @FXML
    private Button exitBtn;

    @FXML
    public void initialize() {
        // Statically resolved via FXML and CSS for robust Maven compilation
    }

    private void playClickSfx() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
    }

    @FXML
    private void handleNewGame() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.NEW_GAME);
    }

    @FXML
    private void handleLoadGame() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.LOAD_GAME);
    }

    @FXML
    private void handleManagePlugins() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MANAGE_PLUGINS);
    }

    @FXML
    private void handleExit() {
        playClickSfx();
        Platform.exit();
    }
}
