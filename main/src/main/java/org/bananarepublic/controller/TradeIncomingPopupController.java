package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.bananarepublic.core.game.ResourceType;
import java.util.Map;

public class TradeIncomingPopupController {

    @FXML private StackPane rootPane;
    @FXML private StackPane proposerPlayerCircle;
    @FXML private StackPane responderPlayerCircle;
    @FXML private HBox offerBox;
    @FXML private HBox wantBox;
    @FXML private Button editBtn;
    @FXML private Button rejectBtn;
    @FXML private Button acceptBtn;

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
            proposerPlayerCircle.setStyle("-fx-background-color: " + proposerColorHex + "; -fx-background-radius: 50%; -fx-border-color: white; -fx-border-radius: 50%; -fx-border-width: 2.5;");
        }
        if (responderPlayerCircle != null && responderColorHex != null) {
            responderPlayerCircle.setStyle("-fx-background-color: " + responderColorHex + "; -fx-background-radius: 50%; -fx-border-color: white; -fx-border-radius: 50%; -fx-border-width: 2.5;");
        }

        populateCards(offerBox, offer);
        populateCards(wantBox, want);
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
    private void handleAccept() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (callback != null) callback.onAccept();
        closePopup();
    }

    @FXML
    private void handleReject() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (callback != null) callback.onReject();
        closePopup();
    }

    @FXML
    private void handleCounterOffer() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (callback != null) callback.onCounterOffer();
        closePopup();
    }

    private void closePopup() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
