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
 * TradeIncomingPopupController represents the Trade incoming popup controller class.
 */
public class TradeIncomingPopupController extends BaseController {

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;
    /**
     * The proposer player circle.
     */
    @FXML
    private StackPane proposerPlayerCircle;
    /**
     * The responder player circle.
     */
    @FXML
    private StackPane responderPlayerCircle;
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
    /**
     * The edit btn.
     */
    @FXML
    private Button editBtn;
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
     * The callback.
     */
    private IncomingTradeCallback callback;

    /**
     * IncomingTradeCallback represents the Incoming trade callback interface.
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
     * Init.
     *
     * @param proposerColorHex the proposer color hex
     * @param responderColorHex the responder color hex
     * @param offer the offer
     * @param want the want
     * @param callback the callback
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
     * Close popup.
     */
    private void closePopup() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
