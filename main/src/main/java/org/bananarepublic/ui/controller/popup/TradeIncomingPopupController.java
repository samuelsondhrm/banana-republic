package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.util.CardUIHelper;
import java.util.Map;

public class TradeIncomingPopupController extends BaseController {

    @FXML
    private StackPane rootPane;
    @FXML
    private StackPane proposerPlayerCircle;
    @FXML
    private StackPane responderPlayerCircle;
    @FXML
    private HBox offerBox;
    @FXML
    private HBox wantBox;
    @FXML
    private Button editBtn;
    @FXML
    private Button rejectBtn;
    @FXML
    private Button acceptBtn;

    private IncomingTradeCallback callback;

    public interface IncomingTradeCallback {
        void onAccept();

        void onReject();

        void onCounterOffer();
    }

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

    @FXML
    private void handleAccept() {
        playClickSfx();
        if (callback != null)
            callback.onAccept();
        closePopup();
    }

    @FXML
    private void handleReject() {
        playClickSfx();
        if (callback != null)
            callback.onReject();
        closePopup();
    }

    @FXML
    private void handleCounterOffer() {
        playClickSfx();
        if (callback != null)
            callback.onCounterOffer();
        closePopup();
    }

    private void closePopup() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
