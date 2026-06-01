package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import org.bananarepublic.core.game.ResourceType;
import org.bananarepublic.viewmodel.GameViewModel;
import org.bananarepublic.viewmodel.PlayerViewModel;

import java.util.HashMap;
import java.util.Map;

public class TradePopupController {

    @FXML
    private StackPane rootPane;

    @FXML
    private Circle playerColorCircle;

    @FXML
    private HBox wantCardsContainer;

    @FXML
    private HBox offerCardsContainer;

    // --- Buttons ---
    @FXML private Button tradeBankBtn;
    @FXML private Button tradePlayerBtn;

    private GameViewModel gameVM;
    private PlayerViewModel activePlayer;
    private final Map<ResourceType, Integer> wantSelection = new HashMap<>();
    private final Map<ResourceType, Integer> offerSelection = new HashMap<>();
    private TradeCallback callback;

    public interface TradeCallback {
        void onTradeToBank(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want);
        void onTradeToPlayer(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want);
        void onClosed();
    }

    public void init(GameViewModel gameVM, TradeCallback callback) {
        this.gameVM = gameVM;
        this.callback = callback;

        int activeId = gameVM.currentPlayerIdProperty().get();
        this.activePlayer = gameVM.getPlayerViewModels().stream()
                .filter(p -> p.getPlayerId() == activeId)
                .findFirst().orElse(null);

        for (ResourceType type : ResourceType.values()) {
            wantSelection.put(type, 0);
            offerSelection.put(type, 0);
        }

        if (activePlayer != null && playerColorCircle != null) {
            try {
                playerColorCircle.setFill(Color.web(activePlayer.colorIdProperty().get()));
            } catch (Exception e) {
                playerColorCircle.setFill(Color.GRAY);
            }
        }

        updateUI();
    }

    private void updateUI() {
        if (wantCardsContainer != null) {
            wantCardsContainer.getChildren().clear();
            for (Map.Entry<ResourceType, Integer> entry : wantSelection.entrySet()) {
                ResourceType type = entry.getKey();
                int count = entry.getValue();
                if (count > 0) {
                    wantCardsContainer.getChildren().add(createCardStack(type, count));
                }
            }
        }

        if (offerCardsContainer != null) {
            offerCardsContainer.getChildren().clear();
            for (Map.Entry<ResourceType, Integer> entry : offerSelection.entrySet()) {
                ResourceType type = entry.getKey();
                int count = entry.getValue();
                if (count > 0) {
                    offerCardsContainer.getChildren().add(createCardStack(type, count));
                }
            }
        }

        int wantTotal = getSum(wantSelection);
        int offerTotal = getSum(offerSelection);

        boolean hasSameResourceTrade = false;
        for (ResourceType type : ResourceType.values()) {
            if (offerSelection.getOrDefault(type, 0) > 0 && wantSelection.getOrDefault(type, 0) > 0) {
                hasSameResourceTrade = true;
                break;
            }
        }

        tradeBankBtn.setDisable(wantTotal == 0 || offerTotal == 0 || hasSameResourceTrade);
        tradePlayerBtn.setDisable(wantTotal == 0 || offerTotal == 0 || hasSameResourceTrade);
    }

    private StackPane createCardStack(ResourceType type, int count) {
        StackPane stack = new StackPane();
        stack.setAlignment(Pos.CENTER_LEFT);
        
        int visualCardsCount = Math.min(count, 4);
        double step = 6.0;
        for (int i = 0; i < visualCardsCount; i++) {
            ImageView cardImg = createCardImageView(type);
            double leftMargin = i * step;
            double rightMargin = (visualCardsCount - 1 - i) * step;
            
            StackPane.setMargin(cardImg, new Insets(0, rightMargin, 0, leftMargin));
            stack.getChildren().add(cardImg);
        }

        if (count > 0) {
            Label badgeLabel = new Label(String.valueOf(count));
            badgeLabel.setStyle("-fx-background-color: #2962bd; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-family: 'Cinzel Bold', 'Cinzel'; " +
                                "-fx-font-size: 10px; " +
                                "-fx-font-weight: bold; " +
                                "-fx-background-radius: 10; " +
                                "-fx-min-width: 18px; " +
                                "-fx-min-height: 18px; " +
                                "-fx-max-width: 18px; " +
                                "-fx-max-height: 18px; " +
                                "-fx-alignment: center; " +
                                "-fx-padding: 0;");
            StackPane.setAlignment(badgeLabel, Pos.TOP_RIGHT);
            StackPane.setMargin(badgeLabel, new Insets(-5, -5, 0, 0));
            stack.getChildren().add(badgeLabel);
        }

        return stack;
    }

    private ImageView createCardImageView(ResourceType type) {
        ImageView imgView = new ImageView();
        String path = "";
        switch (type) {
            case KAYU: path = "/assets/wood-card.png"; break;
            case BATU_BATA: path = "/assets/brick-card.png"; break;
            case GANDUM: path = "/assets/wheat-card.png"; break;
            case BIJIH: path = "/assets/ore-card.png"; break;
            case PISANG: path = "/assets/banana-card.png"; break;
        }
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            imgView.setImage(img);
            imgView.setFitWidth(30.0);
            imgView.setFitHeight(45.0);
            imgView.setPreserveRatio(false);
        } catch (Exception e) {
            System.err.println("Error loading card asset in TradePopup: " + e.getMessage());
        }
        return imgView;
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

    // --- WANT Adjustments ---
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

    // --- OFFER Adjustments ---
    @FXML private void offerKayuMinus() { adjustSelection(offerSelection, ResourceType.KAYU, -1, getMaxResource(ResourceType.KAYU)); }
    @FXML private void offerKayuPlus() { adjustSelection(offerSelection, ResourceType.KAYU, 1, getMaxResource(ResourceType.KAYU)); }
    @FXML private void offerBatuMinus() { adjustSelection(offerSelection, ResourceType.BATU_BATA, -1, getMaxResource(ResourceType.BATU_BATA)); }
    @FXML private void offerBatuPlus() { adjustSelection(offerSelection, ResourceType.BATU_BATA, 1, getMaxResource(ResourceType.BATU_BATA)); }
    @FXML private void offerGandumMinus() { adjustSelection(offerSelection, ResourceType.GANDUM, -1, getMaxResource(ResourceType.GANDUM)); }
    @FXML private void offerGandumPlus() { adjustSelection(offerSelection, ResourceType.GANDUM, 1, getMaxResource(ResourceType.GANDUM)); }
    @FXML private void offerBijihMinus() { adjustSelection(offerSelection, ResourceType.BIJIH, -1, getMaxResource(ResourceType.BIJIH)); }
    @FXML private void offerBijihPlus() { adjustSelection(offerSelection, ResourceType.BIJIH, 1, getMaxResource(ResourceType.BIJIH)); }
    @FXML private void offerPisangMinus() { adjustSelection(offerSelection, ResourceType.PISANG, -1, getMaxResource(ResourceType.PISANG)); }
    @FXML private void offerPisangPlus() { adjustSelection(offerSelection, ResourceType.PISANG, 1, getMaxResource(ResourceType.PISANG)); }

    private int getMaxResource(ResourceType type) {
        if (activePlayer == null) return 0;
        return activePlayer.getResourceCount(type);
    }

    private void adjustSelection(Map<ResourceType, Integer> map, ResourceType type, int delta, int maxVal) {
        int current = map.get(type);
        int next = current + delta;
        if (next >= 0 && next <= maxVal) {
            map.put(type, next);
            org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/trade-sfx.mp3");
            updateUI();
        }
    }

    @FXML
    private void handleTradeBank() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (callback != null) {
            callback.onTradeToBank(offerSelection, wantSelection);
        }
    }

    @FXML
    private void handleTradePlayer() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (callback != null) {
            callback.onTradeToPlayer(offerSelection, wantSelection);
        }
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
