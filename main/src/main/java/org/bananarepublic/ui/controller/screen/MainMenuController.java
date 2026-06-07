package org.bananarepublic.ui.controller.screen;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.navigation.SceneRouter;

/**
 * Controller for the MainMenu sub-screen.
 * Routes action events to the SceneRouter singleton and handles application
 * exit.
 */
public class MainMenuController extends BaseController {
    /**
     * Constructs a new MainMenuController.
     */
    public MainMenuController() {
    }

    /**
     * The new game btn.
     */
    @FXML
    private Button newGameBtn;

    /**
     * The load game btn.
     */
    @FXML
    private Button loadGameBtn;

    /**
     * The manage plugins btn.
     */
    @FXML
    private Button managePluginsBtn;

    /**
     * The exit btn.
     */
    @FXML
    private Button exitBtn;

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        // Statically resolved via FXML and CSS for robust Maven compilation
    }

    /**
     * Handle new game.
     */
    @FXML
    private void handleNewGame() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.NEW_GAME);
    }

    /**
     * Handle load game.
     */
    @FXML
    private void handleLoadGame() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.LOAD_GAME);
    }

    /**
     * Handle manage plugins.
     */
    @FXML
    private void handleManagePlugins() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MANAGE_PLUGINS);
    }

    /**
     * Handle exit.
     */
    @FXML
    private void handleExit() {
        playClickSfx();
        Platform.exit();
    }
}
