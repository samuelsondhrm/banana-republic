package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.bananarepublic.core.game.ResourceType;

import java.util.Map;

public class TradeResultPopupController {

    @FXML
    private StackPane rootPane;

    @FXML
    private Label titleLabel;

    @FXML
    private Label messageLabel;

    // --- Counter Offer specific layouts ---
    @FXML
    private VBox counterBox;

    @FXML
    private Label proposerLabel;

    @FXML
    private Label offerLabel;

    @FXML
    private Label wantLabel;

    // --- Buttons ---
    @FXML
    private Button okBtn;

    @FXML
    private HBox choiceBox;

    private Runnable onOk;
    private Runnable onAccept;
    private Runnable onReject;

    public void setupStatus(String title, String message, Runnable onOk) {
        this.onOk = onOk;
        titleLabel.setText(title);
        messageLabel.setText(message);
        counterBox.setVisible(false);
        counterBox.setManaged(false);
        okBtn.setVisible(true);
        okBtn.setManaged(true);
        choiceBox.setVisible(false);
        choiceBox.setManaged(false);
    }

    public void setupCounterOffer(String counterPlayerName, 
                                  Map<ResourceType, Integer> offer, 
                                  Map<ResourceType, Integer> want,
                                  Runnable onAccept, 
                                  Runnable onReject) {
        this.onAccept = onAccept;
        this.onReject = onReject;

        titleLabel.setText("COUNTER OFFER RECEIVED");
        messageLabel.setText(counterPlayerName + " has proposed a counter offer!");

        proposerLabel.setText(counterPlayerName + " offers:");
        offerLabel.setText(formatResources(offer));
        wantLabel.setText(formatResources(want));

        counterBox.setVisible(true);
        counterBox.setManaged(true);
        okBtn.setVisible(false);
        okBtn.setManaged(false);
        choiceBox.setVisible(true);
        choiceBox.setManaged(true);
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
    private void handleOk() {
        if (onOk != null) {
            onOk.run();
        }
        closePopup();
    }

    @FXML
    private void handleAccept() {
        if (onAccept != null) {
            onAccept.run();
        }
        closePopup();
    }

    @FXML
    private void handleReject() {
        if (onReject != null) {
            onReject.run();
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
