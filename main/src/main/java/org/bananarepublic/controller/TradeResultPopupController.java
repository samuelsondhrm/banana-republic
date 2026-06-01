package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.bananarepublic.core.game.ResourceType;

import java.util.Map;

public class TradeResultPopupController extends BaseController {

    @FXML
    private StackPane rootPane;

    @FXML
    private VBox statusBox;

    @FXML
    private Label titleLabel;

    @FXML
    private Label messageLabel;

    // --- Counter Offer specific layouts ---
    @FXML
    private VBox counterBox;

    @FXML
    private Label counterTitleLabel;

    @FXML
    private StackPane counterPlayerCircle;

    @FXML
    private StackPane myPlayerCircle;

    @FXML
    private HBox offerBox;

    @FXML
    private HBox wantBox;

    // --- Buttons ---
    @FXML
    private Button okBtn;

    @FXML
    private Button counterBtn;

    @FXML
    private Button rejectBtn;

    @FXML
    private Button acceptBtn;

    private Runnable onOk;
    private Runnable onAccept;
    private Runnable onReject;
    private Runnable onCounter;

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
            counterPlayerCircle.setStyle("-fx-background-color: " + counterPlayerColorHex + "; -fx-background-radius: 50%;");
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


    @FXML
    private void handleOk() {
        playClickSfx();
        if (onOk != null) {
            onOk.run();
        }
        closePopup();
    }

    @FXML
    private void handleAccept() {
        playClickSfx();
        if (onAccept != null) {
            onAccept.run();
        }
        closePopup();
    }

    @FXML
    private void handleReject() {
        playClickSfx();
        if (onReject != null) {
            onReject.run();
        }
        closePopup();
    }

    @FXML
    private void handleCounter() {
        playClickSfx();
        if (onCounter != null) {
            onCounter.run();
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
