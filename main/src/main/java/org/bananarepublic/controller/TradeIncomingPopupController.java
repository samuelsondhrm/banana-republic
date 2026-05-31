package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.bananarepublic.core.game.ResourceType;

import java.util.Map;

public class TradeIncomingPopupController {

    @FXML
    private StackPane rootPane;

    @FXML
    private Label proposerLabel;

    @FXML
    private Label offerLabel;

    @FXML
    private Label responderLabel;

    @FXML
    private Label wantLabel;

    private Map<ResourceType, Integer> offer;
    private Map<ResourceType, Integer> want;
    private IncomingTradeCallback callback;

    public interface IncomingTradeCallback {
        void onAccept();
        void onReject();
        void onCounterOffer();
    }

    public void init(String proposerName, String responderName,
                     Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want,
                     IncomingTradeCallback callback) {
        this.offer = offer;
        this.want = want;
        this.callback = callback;

        proposerLabel.setText(proposerName + " offers:");
        responderLabel.setText("In exchange, they want from " + responderName + ":");

        offerLabel.setText(formatResources(offer));
        wantLabel.setText(formatResources(want));
    }

    private String formatResources(Map<ResourceType, Integer> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<ResourceType, Integer> entry : map.entrySet()) {
            if (entry.getValue() > 0) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(entry.getValue()).append(" ").append(getIcon(entry.getKey())).append(" ").append(entry.getKey().name());
            }
        }
        return sb.length() == 0 ? "None" : sb.toString();
    }

    private String getIcon(ResourceType type) {
        switch (type) {
            case KAYU: return "🪵";
            case BATU_BATA: return "🧱";
            case GANDUM: return "🌾";
            case BIJIH: return "🪨";
            case PISANG: return "🍌";
            default: return "";
        }
    }

    @FXML
    private void handleAccept() {
        if (callback != null) {
            callback.onAccept();
        }
        closePopup();
    }

    @FXML
    private void handleReject() {
        if (callback != null) {
            callback.onReject();
        }
        closePopup();
    }

    @FXML
    private void handleCounterOffer() {
        if (callback != null) {
            callback.onCounterOffer();
        }
        closePopup();
    }

    private void closePopup() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
