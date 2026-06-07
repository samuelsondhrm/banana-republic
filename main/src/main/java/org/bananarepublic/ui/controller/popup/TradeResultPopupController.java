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
 * TradeResultPopupController represents the Trade result popup controller class.
 */
public class TradeResultPopupController extends BaseController {

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;

    /**
     * The status box.
     */
    @FXML
    private VBox statusBox;

    /**
     * The title label.
     */
    @FXML
    private Label titleLabel;

    /**
     * The message label.
     */
    @FXML
    private Label messageLabel;

    // --- Counter Offer specific layouts ---
    /**
     * The counter box.
     */
    @FXML
    private VBox counterBox;

    /**
     * The counter title label.
     */
    @FXML
    private Label counterTitleLabel;

    /**
     * The counter player circle.
     */
    @FXML
    private StackPane counterPlayerCircle;

    /**
     * The my player circle.
     */
    @FXML
    private StackPane myPlayerCircle;

    /**
     * The offer box.
     */
    @FXML
    private HBox offerBox;

    /**
     * The want box.
     */
    @FXML
    private HBox wantBox;

    // --- Buttons ---
    /**
     * The ok btn.
     */
    @FXML
    private Button okBtn;

    /**
     * The counter btn.
     */
    @FXML
    private Button counterBtn;

    /**
     * The reject btn.
     */
    @FXML
    private Button rejectBtn;

    /**
     * The accept btn.
     */
    @FXML
    private Button acceptBtn;

    /**
     * The on ok.
     */
    private Runnable onOk;
    /**
     * The on accept.
     */
    private Runnable onAccept;
    /**
     * The on reject.
     */
    private Runnable onReject;
    /**
     * The on counter.
     */
    private Runnable onCounter;

    /**
     * Setup status.
     *
     * @param title the title
     * @param message the message
     * @param onOk the on ok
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
     * Setup counter offer.
     *
     * @param counterPlayerName the counter player name
     * @param counterPlayerColorHex the counter player color hex
     * @param myPlayerColorHex the my player color hex
     * @param offer the offer
     * @param want the want
     * @param onAccept the on accept
     * @param onReject the on reject
     * @param onCounter the on counter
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
