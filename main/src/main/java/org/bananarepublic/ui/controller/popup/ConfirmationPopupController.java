package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.bananarepublic.ui.controller.base.BaseController;

/**
 * Generic Controller for dynamic ConfirmationPopup dialogue.
 * Supports custom message setup and lambda function executions.
 */
public class ConfirmationPopupController extends BaseController {
    /**
     * Constructs a new ConfirmationPopupController.
     */
    public ConfirmationPopupController() {
    }

    /**
     * The popup root.
     */
    @FXML
    private StackPane popupRoot;

    /**
     * The message label.
     */
    @FXML
    private Label messageLabel;

    /**
     * The yes btn.
     */
    @FXML
    private Button yesBtn;

    /**
     * The no btn.
     */
    @FXML
    private Button noBtn;

    /**
     * The on confirm.
     */
    private Runnable onConfirm;

    /**
     * Initializes the popup with dynamic message and confirm callback.
     * 
     * @param message   text to show
     * @param onConfirm runnable to execute when clicked YES
     */
    public void init(String message, Runnable onConfirm) {
        messageLabel.setText(message);
        this.onConfirm = onConfirm;
    }

    /**
     * Handle yes.
     */
    @FXML
    private void handleYes() {
        playClickSfx();
        if (onConfirm != null) {
            onConfirm.run();
        }
        closePopup();
    }

    /**
     * Handle no.
     */
    @FXML
    private void handleNo() {
        playClickSfx();
        closePopup();
    }

    /**
     * Close popup.
     */
    private void closePopup() {
        if (popupRoot != null && popupRoot.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) popupRoot.getParent();
            parent.getChildren().remove(popupRoot);
        }
    }
}
