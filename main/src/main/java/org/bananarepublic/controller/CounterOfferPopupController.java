package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import org.bananarepublic.core.game.ResourceType;
import org.bananarepublic.viewmodel.PlayerViewModel;

import java.util.HashMap;
import java.util.Map;

public class CounterOfferPopupController {

    @FXML
    private StackPane rootPane;

    @FXML
    private Circle counterPlayerCircle;

    @FXML
    private Circle proposerPlayerCircle;

    @FXML
    private HBox wantCardsContainer;

    @FXML
    private HBox offerCardsContainer;

    @FXML
    private Button submitBtn;

    private PlayerViewModel counterPlayer; // the player making the counter offer
    private PlayerViewModel proposerPlayer; // the player who proposed the original trade
    private final Map<ResourceType, Integer> wantSelection = new HashMap<>();
    private final Map<ResourceType, Integer> offerSelection = new HashMap<>();
    private CounterOfferCallback callback;

    public interface CounterOfferCallback {
        void onSubmit(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want);
        void onClosed();
    }

    public void init(PlayerViewModel counterPlayer, 
                     PlayerViewModel proposerPlayer,
                     Map<ResourceType, Integer> initialWantByProposer, // proposer's want is what counterPlayer is asked to GIVE (offer)
                     Map<ResourceType, Integer> initialOfferByProposer, // proposer's offer is what counterPlayer will RECEIVE (want)
                     CounterOfferCallback callback) {
        this.counterPlayer = counterPlayer;
        this.proposerPlayer = proposerPlayer;
        this.callback = callback;

        if (counterPlayerCircle != null && counterPlayer.colorIdProperty().get() != null) {
            counterPlayerCircle.setFill(Color.web(counterPlayer.colorIdProperty().get()));
        }
        if (proposerPlayerCircle != null && proposerPlayer.colorIdProperty().get() != null) {
            proposerPlayerCircle.setFill(Color.web(proposerPlayer.colorIdProperty().get()));
        }

        // Initialize selections pre-filled with swapped values
        for (ResourceType type : ResourceType.values()) {
            this.offerSelection.put(type, initialWantByProposer.getOrDefault(type, 0));
            this.wantSelection.put(type, initialOfferByProposer.getOrDefault(type, 0));
        }

        updateUI();
    }

    private void updateUI() {
        int wantTotal = getSum(wantSelection);
        int offerTotal = getSum(offerSelection);

        boolean hasSameResourceTrade = false;
        for (ResourceType type : ResourceType.values()) {
            if (offerSelection.getOrDefault(type, 0) > 0 && wantSelection.getOrDefault(type, 0) > 0) {
                hasSameResourceTrade = true;
                break;
            }
        }

        submitBtn.setDisable(wantTotal == 0 || offerTotal == 0 || hasSameResourceTrade);
        
        updateCardsDisplay(wantCardsContainer, wantSelection);
        updateCardsDisplay(offerCardsContainer, offerSelection);
    }

    private void updateCardsDisplay(HBox container, Map<ResourceType, Integer> selection) {
        if (container == null) return;
        container.getChildren().clear();
        for (ResourceType type : ResourceType.values()) {
            int count = selection.getOrDefault(type, 0);
            if (count > 0) {
                try {
                    javafx.scene.image.Image img = new javafx.scene.image.Image(getClass().getResourceAsStream(getCardImagePath(type)));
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
                    
                    container.getChildren().add(cardStack);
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

    private int getSum(Map<ResourceType, Integer> map) {
        int sum = 0;
        for (int count : map.values()) {
            sum += count;
        }
        return sum;
    }

    // --- WANT Adjustments (Proposer's Give, what CounterPlayer wants) ---
    @FXML private void wantKayuMinus() { adjustSelection(wantSelection, ResourceType.KAYU, -1, 99); }
    @FXML private void wantKayuPlus() { adjustSelection(wantSelection, ResourceType.KAYU, 1, 99); }
    @FXML private void wantBatuMinus() { adjustSelection(wantSelection, ResourceType.BATU_BATA, -1, 99); }
    @FXML private void wantBatuPlus() { adjustSelection(wantSelection, ResourceType.BATU_BATA, 1, 99); }
    @FXML private void wantGandumMinus() { adjustSelection(wantSelection, ResourceType.GANDUM, -1, 99); }
    @FXML private void wantGandumPlus() { adjustSelection(wantSelection, ResourceType.GANDUM, 1, 99); }
    @FXML private void wantBijihMinus() { adjustSelection(wantSelection, ResourceType.BIJIH, -1, 99); }
    @FXML private void wantBijihPlus() { adjustSelection(wantSelection, ResourceType.BIJIH, 1, 99); }
    @FXML private void wantPisangMinus() { adjustSelection(wantSelection, ResourceType.PISANG, -1, 99); }
    @FXML private void wantPisangPlus() { adjustSelection(wantSelection, ResourceType.PISANG, 1, 99); }

    // --- OFFER Adjustments (CounterPlayer's Give, so limited by CounterPlayer's resources) ---
    @FXML private void offerKayuMinus() { adjustSelection(offerSelection, ResourceType.KAYU, -1, getMaxResourceCounterPlayer(ResourceType.KAYU)); }
    @FXML private void offerKayuPlus() { adjustSelection(offerSelection, ResourceType.KAYU, 1, getMaxResourceCounterPlayer(ResourceType.KAYU)); }
    @FXML private void offerBatuMinus() { adjustSelection(offerSelection, ResourceType.BATU_BATA, -1, getMaxResourceCounterPlayer(ResourceType.BATU_BATA)); }
    @FXML private void offerBatuPlus() { adjustSelection(offerSelection, ResourceType.BATU_BATA, 1, getMaxResourceCounterPlayer(ResourceType.BATU_BATA)); }
    @FXML private void offerGandumMinus() { adjustSelection(offerSelection, ResourceType.GANDUM, -1, getMaxResourceCounterPlayer(ResourceType.GANDUM)); }
    @FXML private void offerGandumPlus() { adjustSelection(offerSelection, ResourceType.GANDUM, 1, getMaxResourceCounterPlayer(ResourceType.GANDUM)); }
    @FXML private void offerBijihMinus() { adjustSelection(offerSelection, ResourceType.BIJIH, -1, getMaxResourceCounterPlayer(ResourceType.BIJIH)); }
    @FXML private void offerBijihPlus() { adjustSelection(offerSelection, ResourceType.BIJIH, 1, getMaxResourceCounterPlayer(ResourceType.BIJIH)); }
    @FXML private void offerPisangMinus() { adjustSelection(offerSelection, ResourceType.PISANG, -1, getMaxResourceCounterPlayer(ResourceType.PISANG)); }
    @FXML private void offerPisangPlus() { adjustSelection(offerSelection, ResourceType.PISANG, 1, getMaxResourceCounterPlayer(ResourceType.PISANG)); }

    private int getMaxResourceCounterPlayer(ResourceType type) {
        if (counterPlayer == null) return 0;
        return counterPlayer.getResourceCount(type);
    }

    private int getMaxResourceProposer(ResourceType type) {
        if (proposerPlayer == null) return 0;
        return proposerPlayer.getResourceCount(type);
    }

    private void adjustSelection(Map<ResourceType, Integer> map, ResourceType type, int delta, int maxVal) {
        int current = map.getOrDefault(type, 0);
        int next = current + delta;
        if (next >= 0 && next <= maxVal) {
            map.put(type, next);
            org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/trade-sfx.mp3");
            updateUI();
        }
    }

    @FXML
    private void handleSubmit() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (callback != null) {
            callback.onSubmit(offerSelection, wantSelection);
        }
        closePopup();
    }

    @FXML
    private void handleClose() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (callback != null) {
            callback.onClosed();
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
