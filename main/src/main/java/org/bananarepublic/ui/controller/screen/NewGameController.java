package org.bananarepublic.ui.controller.screen;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.bananarepublic.app.GameSetupContext;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.navigation.SceneRouter;

/**
 * NewGameController represents the New game controller class.
 */
public class NewGameController extends BaseController {
    /**
     * Constructs a new NewGameController.
     */
    public NewGameController() {
    }

    /**
     * The btn3 p.
     */
    @FXML
    private Button btn3P;

    /**
     * The btn4 p.
     */
    @FXML
    private Button btn4P;

    /**
     * The continue btn.
     */
    @FXML
    private Button continueBtn;

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        updateSelectionState();
    }

    /**
     * Handle select3 p.
     */
    @FXML
    private void handleSelect3P() {
        playClickSfx();
        GameSetupContext.getInstance().setPlayerCount(3);
        updateSelectionState();
    }

    /**
     * Handle select4 p.
     */
    @FXML
    private void handleSelect4P() {
        playClickSfx();
        GameSetupContext.getInstance().setPlayerCount(4);
        updateSelectionState();
    }

    /**
     * Update selection state.
     */
    private void updateSelectionState() {
        int count = GameSetupContext.getInstance().getPlayerCount();

        btn3P.setStyle("");
        btn4P.setStyle("");

        if (count == 3) {
            btn3P.setStyle("-fx-background-color: #724921, #b78853;");
        } else if (count == 4) {
            btn4P.setStyle("-fx-background-color: #724921, #b78853;");
        }

        continueBtn.setDisable(count == 0);
    }

    /**
     * Handle continue.
     */
    @FXML
    private void handleContinue() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.PLAYER_SETTINGS);
    }

    /**
     * Handle back.
     */
    @FXML
    private void handleBack() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
    }
}
