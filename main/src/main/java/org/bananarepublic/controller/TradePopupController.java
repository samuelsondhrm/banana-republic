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
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.viewmodel.GameViewModel;
import org.bananarepublic.viewmodel.PlayerViewModel;

import java.util.HashMap;
import java.util.Map;

public class TradePopupController extends BaseController {

    @FXML
    private StackPane rootPane;

    @FXML
    private Circle playerColorCircle;

    @FXML
    private HBox wantCardsContainer;

    @FXML
    private HBox offerCardsContainer;

    // --- Buttons ---
    @FXML
    private Button tradeBankBtn;
    @FXML
    private Button tradePlayerBtn;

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
                    wantCardsContainer.getChildren().add(CardUIHelper.buildCardStack(type, count, 35, 50));
                }
            }
        }

        if (offerCardsContainer != null) {
            offerCardsContainer.getChildren().clear();
            for (Map.Entry<ResourceType, Integer> entry : offerSelection.entrySet()) {
                ResourceType type = entry.getKey();
                int count = entry.getValue();
                if (count > 0) {
                    offerCardsContainer.getChildren().add(CardUIHelper.buildCardStack(type, count, 35, 50));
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

    private int getSum(Map<ResourceType, Integer> map) {
        int sum = 0;
        for (int count : map.values()) {
            sum += count;
        }
        return sum;
    }

    // --- WANT Adjustments ---
    @FXML
    private void wantKayuMinus() {
        adjustSelection(wantSelection, ResourceType.WOOD, -1, 99);
    }

    @FXML
    private void wantKayuPlus() {
        adjustSelection(wantSelection, ResourceType.WOOD, 1, 99);
    }

    @FXML
    private void wantBatuMinus() {
        adjustSelection(wantSelection, ResourceType.BRICK, -1, 99);
    }

    @FXML
    private void wantBatuPlus() {
        adjustSelection(wantSelection, ResourceType.BRICK, 1, 99);
    }

    @FXML
    private void wantGandumMinus() {
        adjustSelection(wantSelection, ResourceType.GRAIN, -1, 99);
    }

    @FXML
    private void wantGandumPlus() {
        adjustSelection(wantSelection, ResourceType.GRAIN, 1, 99);
    }

    @FXML
    private void wantBijihMinus() {
        adjustSelection(wantSelection, ResourceType.ORE, -1, 99);
    }

    @FXML
    private void wantBijihPlus() {
        adjustSelection(wantSelection, ResourceType.ORE, 1, 99);
    }

    @FXML
    private void wantPisangMinus() {
        adjustSelection(wantSelection, ResourceType.BANANA, -1, 99);
    }

    @FXML
    private void wantPisangPlus() {
        adjustSelection(wantSelection, ResourceType.BANANA, 1, 99);
    }

    // --- OFFER Adjustments ---
    @FXML
    private void offerKayuMinus() {
        adjustSelection(offerSelection, ResourceType.WOOD, -1, getMaxResource(ResourceType.WOOD));
    }

    @FXML
    private void offerKayuPlus() {
        adjustSelection(offerSelection, ResourceType.WOOD, 1, getMaxResource(ResourceType.WOOD));
    }

    @FXML
    private void offerBatuMinus() {
        adjustSelection(offerSelection, ResourceType.BRICK, -1, getMaxResource(ResourceType.BRICK));
    }

    @FXML
    private void offerBatuPlus() {
        adjustSelection(offerSelection, ResourceType.BRICK, 1, getMaxResource(ResourceType.BRICK));
    }

    @FXML
    private void offerGandumMinus() {
        adjustSelection(offerSelection, ResourceType.GRAIN, -1, getMaxResource(ResourceType.GRAIN));
    }

    @FXML
    private void offerGandumPlus() {
        adjustSelection(offerSelection, ResourceType.GRAIN, 1, getMaxResource(ResourceType.GRAIN));
    }

    @FXML
    private void offerBijihMinus() {
        adjustSelection(offerSelection, ResourceType.ORE, -1, getMaxResource(ResourceType.ORE));
    }

    @FXML
    private void offerBijihPlus() {
        adjustSelection(offerSelection, ResourceType.ORE, 1, getMaxResource(ResourceType.ORE));
    }

    @FXML
    private void offerPisangMinus() {
        adjustSelection(offerSelection, ResourceType.BANANA, -1, getMaxResource(ResourceType.BANANA));
    }

    @FXML
    private void offerPisangPlus() {
        adjustSelection(offerSelection, ResourceType.BANANA, 1, getMaxResource(ResourceType.BANANA));
    }

    private int getMaxResource(ResourceType type) {
        if (activePlayer == null)
            return 0;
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
        playClickSfx();
        if (callback != null) {
            callback.onTradeToBank(offerSelection, wantSelection);
        }
    }

    @FXML
    private void handleTradePlayer() {
        playClickSfx();
        if (callback != null) {
            callback.onTradeToPlayer(offerSelection, wantSelection);
        }
    }

    @FXML
    private void handleClose() {
        playClickSfx();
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
