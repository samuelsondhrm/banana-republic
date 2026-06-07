package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.util.CardUIHelper;

import java.util.Map;

/**
 * Controller for trade status messages and counter-offer response prompts.
 */
public class TradeResultPopupController extends BaseController {
    /**
     * Constructs a new TradeResultPopupController.
     */
    public TradeResultPopupController() {
    }

    /**
     * Popup root used for closing/removal.
     */
    @FXML
    private StackPane rootPane;

    /**
     * Container shown for simple trade status messages.
     */
    @FXML
    private VBox statusBox;

    /**
     * Status title label.
     */
    @FXML
    private Label titleLabel;

    /**
     * Status message label.
     */
    @FXML
    private Label messageLabel;

    // --- Counter Offer specific layouts ---
    /**
     * Container shown for counter-offer details.
     */
    @FXML
    private VBox counterBox;

    /**
     * Title label naming the counter-offer player.
     */
    @FXML
    private Label counterTitleLabel;

    /**
     * Color marker for the player who made the counter-offer.
     */
    @FXML
    private StackPane counterPlayerCircle;

    /**
     * Color marker for the current player.
     */
    @FXML
    private StackPane myPlayerCircle;

    /**
     * Container for resources offered in the counter-offer.
     */
    @FXML
    private HBox offerBox;

    /**
     * Container for resources requested in the counter-offer.
     */
    @FXML
    private HBox wantBox;

    // --- Buttons ---
    /**
     * Button for dismissing a status message.
     */
    @FXML
    private Button okBtn;

    /**
     * Button for making another counter-offer.
     */
    @FXML
    private Button counterBtn;

    /**
     * Button for rejecting a counter-offer.
     */
    @FXML
    private Button rejectBtn;

    /**
     * Button for accepting a counter-offer.
     */
    @FXML
    private Button acceptBtn;

    /**
     * Callback for dismissing a status message.
     */
    private Runnable onOk;
    /**
     * Callback for accepting a counter-offer.
     */
    private Runnable onAccept;
    /**
     * Callback for rejecting a counter-offer.
     */
    private Runnable onReject;
    /**
     * Callback for composing another counter-offer.
     */
    private Runnable onCounter;

    /**
     * Shows a simple status message after a trade action completes or fails.
     *
     * @param title   status title
     * @param message status message
     * @param onOk    callback invoked after the user dismisses the popup
     */
    public void setupStatus(String title, String message, Runnable onOk) {
        this.onOk = onOk;
        titleLabel.setText(title);
        messageLabel.setText(message);

        if (counterBox != null) {
            counterBox.setVisible(false);
            counterBox.setManaged(false);
        }

        if (statusBox != null) {
            statusBox.setVisible(true);
            statusBox.setManaged(true);
        }
    }

    /**
     * Shows an incoming counter-offer and wires the response callbacks.
     *
     * @param counterPlayerName     player who proposed the counter-offer
     * @param counterPlayerColorHex color for the counter-offer player marker
     * @param myPlayerColorHex      color for the current player's marker
     * @param offer                 resources the counter-offer gives
     * @param want                  resources the counter-offer requests
     * @param onAccept              callback for accepting the counter-offer
     * @param onReject              callback for rejecting the counter-offer
     * @param onCounter             callback for making another counter-offer
     */
    public void setupCounterOffer(String counterPlayerName,
            String counterPlayerColorHex,
            String myPlayerColorHex,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want,
            Runnable onAccept,
            Runnable onReject,
            Runnable onCounter) {
        this.onAccept = onAccept;
        this.onReject = onReject;
        this.onCounter = onCounter;

        if (counterTitleLabel != null) {
            counterTitleLabel.setText(counterPlayerName.toUpperCase() + " COUNTERED YOUR OFFER!");
        }

        if (counterPlayerCircle != null && counterPlayerColorHex != null) {
            counterPlayerCircle
                    .setStyle("-fx-background-color: " + counterPlayerColorHex + "; -fx-background-radius: 50%;");
        }
        if (myPlayerCircle != null && myPlayerColorHex != null) {
            myPlayerCircle.setStyle("-fx-background-color: " + myPlayerColorHex + "; -fx-background-radius: 50%;");
        }

        if (offerBox != null) {
            offerBox.getChildren().clear();
            for (Map.Entry<ResourceType, Integer> entry : offer.entrySet()) {
                if (entry.getValue() > 0) {
                    offerBox.getChildren().add(CardUIHelper.buildCardStack(entry.getKey(), entry.getValue(), 35, 50));
                }
            }
        }
        if (wantBox != null) {
            wantBox.getChildren().clear();
            for (Map.Entry<ResourceType, Integer> entry : want.entrySet()) {
                if (entry.getValue() > 0) {
                    wantBox.getChildren().add(CardUIHelper.buildCardStack(entry.getKey(), entry.getValue(), 35, 50));
                }
            }
        }
    }

    /**
     * Handle ok.
     */
    @FXML
    private void handleOk() {
        playClickSfx();
        if (onOk != null) {
            onOk.run();
        }
        closePopup();
    }

    /**
     * Handle accept.
     */
    @FXML
    private void handleAccept() {
        playClickSfx();
        if (onAccept != null) {
            onAccept.run();
        }
        closePopup();
    }

    /**
     * Handle reject.
     */
    @FXML
    private void handleReject() {
        playClickSfx();
        if (onReject != null) {
            onReject.run();
        }
        closePopup();
    }

    /**
     * Handle counter.
     */
    @FXML
    private void handleCounter() {
        playClickSfx();
        if (onCounter != null) {
            onCounter.run();
        }
        closePopup();
    }

    /**
     * Close popup.
     */
    private void closePopup() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
