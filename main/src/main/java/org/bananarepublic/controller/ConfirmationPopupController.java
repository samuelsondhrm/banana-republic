package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/**
 * Generic Controller for dynamic ConfirmationPopup dialogue.
 * Supports custom message setup and lambda function executions.
 */
public class ConfirmationPopupController {

    @FXML
    private StackPane popupRoot;

    @FXML
    private Label messageLabel;

    @FXML
    private Button yesBtn;

    @FXML
    private Button noBtn;

    private Runnable onConfirm;

    /**
     * Initializes the popup with dynamic message and confirm callback.
     * @param message text to show
     * @param onConfirm runnable to execute when clicked YES
     */
    public void init(String message, Runnable onConfirm) {
        messageLabel.setText(message);
        this.onConfirm = onConfirm;
    }

    private void playClickSfx() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
    }

    @FXML
    private void handleYes() {
        playClickSfx();
        if (onConfirm != null) {
            onConfirm.run();
        }
        closePopup();
    }

    @FXML
    private void handleNo() {
        playClickSfx();
        closePopup();
    }

    private void closePopup() {
        if (popupRoot != null && popupRoot.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) popupRoot.getParent();
            parent.getChildren().remove(popupRoot);
        }
    }
}
