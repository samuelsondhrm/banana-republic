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

        populateCards(offerBox, offer);
        populateCards(wantBox, want);

        if (counterBox != null) {
            counterBox.setVisible(true);
            counterBox.setManaged(true);
        }
        if (statusBox != null) {
            statusBox.setVisible(false);
            statusBox.setManaged(false);
        }
    }

    private void populateCards(HBox box, Map<ResourceType, Integer> resources) {
        if (box == null) return;
        box.getChildren().clear();
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            int count = entry.getValue();
            if (count > 0) {
                String imagePath = getCardImagePath(entry.getKey());
                for (int i = 0; i < count; i++) {
                    try {
                        javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView(new javafx.scene.image.Image(getClass().getResourceAsStream(imagePath)));
                        imgView.setFitHeight(50);
                        imgView.setFitWidth(35);
                        imgView.setPreserveRatio(false);
                        box.getChildren().add(imgView);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private String getCardImagePath(ResourceType type) {
        switch (type) {
            case KAYU: return "/assets/wood-card.png";
            case BATU_BATA: return "/assets/brick-card.png";
            case GANDUM: return "/assets/wheat-card.png";
            case BIJIH: return "/assets/ore-card.png";
            case PISANG: return "/assets/banana-card.png";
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

    @FXML
    private void handleCounter() {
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
