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
                try {
                    javafx.scene.image.Image img = new javafx.scene.image.Image(getClass().getResourceAsStream(imagePath));
                    javafx.scene.layout.StackPane cardStack = new javafx.scene.layout.StackPane();
                    cardStack.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    
                    int visualCardsCount = Math.min(count, 4);
                    double step = 6.0;
                    for (int i = 0; i < visualCardsCount; i++) {
                        javafx.scene.image.ImageView cardImg = new javafx.scene.image.ImageView(img);
                        cardImg.setFitWidth(35);
                        cardImg.setFitHeight(50);
                        cardImg.setPreserveRatio(false);
                        
                        double leftMargin = i * step;
                        double rightMargin = (visualCardsCount - 1 - i) * step;
                        javafx.scene.layout.StackPane.setMargin(cardImg, new javafx.geometry.Insets(0, rightMargin, 0, leftMargin));
                        cardStack.getChildren().add(cardImg);
                    }
                    
                    if (count > 1) {
                        javafx.scene.control.Label badge = new javafx.scene.control.Label(String.valueOf(count));
                        badge.setStyle("-fx-background-color: #2962bd; -fx-text-fill: white; -fx-font-family: 'Cinzel Bold', 'Cinzel'; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-min-width: 18px; -fx-min-height: 18px; -fx-max-width: 18px; -fx-max-height: 18px; -fx-alignment: center; -fx-padding: 0;");
                        javafx.scene.layout.StackPane.setAlignment(badge, javafx.geometry.Pos.TOP_RIGHT);
                        javafx.scene.layout.StackPane.setMargin(badge, new javafx.geometry.Insets(-5, -5, 0, 0));
                        cardStack.getChildren().add(badge);
                    }
                    
                    box.getChildren().add(cardStack);
                } catch (Exception e) {
                    e.printStackTrace();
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
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (onOk != null) {
            onOk.run();
        }
        closePopup();
    }

    @FXML
    private void handleAccept() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (onAccept != null) {
            onAccept.run();
        }
        closePopup();
    }

    @FXML
    private void handleReject() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (onReject != null) {
            onReject.run();
        }
        closePopup();
    }

    @FXML
    private void handleCounter() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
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
