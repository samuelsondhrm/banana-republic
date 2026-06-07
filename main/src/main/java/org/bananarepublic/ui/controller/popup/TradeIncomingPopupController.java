package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.util.CardUIHelper;
import java.util.Map;

/**
 * Controller for the popup shown to an inactive player when a domestic trade
 * offer needs a response.
 */
public class TradeIncomingPopupController extends BaseController {
    /**
     * Constructs a new TradeIncomingPopupController.
     */
    public TradeIncomingPopupController() {
    }

    /**
     * Popup root used for closing/removal.
     */
    @FXML
    private StackPane rootPane;
    /**
     * Color marker for the player proposing the trade.
     */
    @FXML
    private StackPane proposerPlayerCircle;
    /**
     * Color marker for the player responding to the trade.
     */
    @FXML
    private StackPane responderPlayerCircle;
    /**
     * Container for resources offered by the proposer.
     */
    @FXML
    private HBox offerBox;
    /**
     * Container for resources requested by the proposer.
     */
    @FXML
    private HBox wantBox;
    /**
     * Button for opening a counter-offer flow.
     */
    @FXML
    private Button editBtn;
    /**
     * Button for rejecting the incoming trade.
     */
    @FXML
    private Button rejectBtn;
    /**
     * Button for accepting the incoming trade.
     */
    @FXML
    private Button acceptBtn;

    /**
     * Callback receiving the chosen trade response.
     */
    private IncomingTradeCallback callback;

    /**
     * Receives the selected response to an incoming domestic trade offer.
     */
    public interface IncomingTradeCallback {
        /**
         * On accept.
         */
        void onAccept();

        /**
         * On reject.
         */
        void onReject();

        /**
         * On counter offer.
         */
        void onCounterOffer();
    }

    /**
     * Populates the popup with player colors, offered resources, requested
     * resources, and a response callback.
     *
     * @param proposerColorHex  color of the player who proposed the trade
     * @param responderColorHex color of the player reviewing the offer
     * @param offer             resources the proposer gives
     * @param want              resources the proposer requests
     * @param callback          callback invoked for accept, reject, or counter-offer
     */
    public void init(String proposerColorHex, String responderColorHex,
            Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want,
            IncomingTradeCallback callback) {
        this.callback = callback;

        if (proposerPlayerCircle != null && proposerColorHex != null) {
            proposerPlayerCircle.setStyle("-fx-background-color: " + proposerColorHex
                    + "; -fx-background-radius: 50%; -fx-border-color: white; -fx-border-radius: 50%; -fx-border-width: 2.5;");
        }
        if (responderPlayerCircle != null && responderColorHex != null) {
            responderPlayerCircle.setStyle("-fx-background-color: " + responderColorHex
                    + "; -fx-background-radius: 50%; -fx-border-color: white; -fx-border-radius: 50%; -fx-border-width: 2.5;");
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
     * Handle accept.
     */
    @FXML
    private void handleAccept() {
        playClickSfx();
        if (callback != null)
            callback.onAccept();
        closePopup();
    }

    /**
     * Handle reject.
     */
    @FXML
    private void handleReject() {
        playClickSfx();
        if (callback != null)
            callback.onReject();
        closePopup();
    }

    /**
     * Handle counter offer.
     */
    @FXML
    private void handleCounterOffer() {
        playClickSfx();
        if (callback != null)
            callback.onCounterOffer();
        closePopup();
    }

    /**
     * Removes this popup from its overlay parent.
     */
    private void closePopup() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
