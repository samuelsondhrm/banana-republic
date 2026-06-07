package org.bananarepublic.ui.controller.screen;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.bananarepublic.app.GameSetupContext;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.navigation.SceneRouter;

public class NewGameController extends BaseController {

    @FXML
    private Button btn3P;

    @FXML
    private Button btn4P;

    @FXML
    private Button continueBtn;

    @FXML
    public void initialize() {
        updateSelectionState();
    }

    @FXML
    private void handleSelect3P() {
        playClickSfx();
        GameSetupContext.getInstance().setPlayerCount(3);
        updateSelectionState();
    }

    @FXML
    private void handleSelect4P() {
        playClickSfx();
        GameSetupContext.getInstance().setPlayerCount(4);
        updateSelectionState();
    }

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

    @FXML
    private void handleContinue() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.PLAYER_SETTINGS);
    }

    @FXML
    private void handleBack() {
        playClickSfx();
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
    }
}
