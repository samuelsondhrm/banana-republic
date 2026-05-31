package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import org.bananarepublic.view.SceneRouter;

import java.io.IOException;

/**
 * Controller for the LoadGame pre-game screen.
 * Safely manages dummy save loadings via confirmation popups.
 */
public class LoadGameController {

    @FXML
    private Button backBtn;

    @FXML
    private void handleLoadSave1() {
        showLoadConfirmation("SAVED GAME 1");
    }

    @FXML
    private void handleLoadSave2() {
        showLoadConfirmation("SAVED GAME 2");
    }

    private void showLoadConfirmation(String saveName) {
        try {
            StackPane root = (StackPane) backBtn.getScene().getRoot();
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/fxml/popups/ConfirmationPopup.fxml")
            );
            Parent popup = loader.load();

            ConfirmationPopupController controller = loader.getController();
            controller.init(
                "Are you sure you want to load\n" + saveName + "?",
                () -> {
                    // Dummy load execution
                    SceneRouter.getInstance().navigateTo(SceneRouter.Screen.GAME);
                }
            );

            root.getChildren().add(popup);
        } catch (IOException e) {
            System.err.println("LoadGameController: Error loading confirmation popup: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() {
        SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
    }
}
