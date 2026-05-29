package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import org.bananarepublic.view.SceneRouter;

public class NewGameController {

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
        GameSetupContext.getInstance().setPlayerCount(3);
        updateSelectionState();
    }

    @FXML
    private void handleSelect4P() {
        GameSetupContext.getInstance().setPlayerCount(4);
        updateSelectionState();
    }

    private void updateSelectionState() {
        int count = GameSetupContext.getInstance().getPlayerCount();
        
        btn3P.setStyle("-fx-border-color: transparent;");
        btn4P.setStyle("-fx-border-color: transparent;");

        if (count == 3) {
            btn3P.setStyle("-fx-border-color: #3498db; -fx-border-width: 4px;");
        } else if (count == 4) {
            btn4P.setStyle("-fx-border-color: #3498db; -fx-border-width: 4px;");
        }

        continueBtn.setDisable(count == 0);
    }

    @FXML
    private void handleContinue() {
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.PLAYER_SETTINGS);
    }

    @FXML
    private void handleBack() {
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
    }
}
