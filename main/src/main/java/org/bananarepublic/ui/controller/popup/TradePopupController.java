package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.util.CardUIHelper;
import org.bananarepublic.ui.viewmodel.GameViewModel;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for composing bank or player trade offers during the active
 * player's trade/build phase.
 */
public class TradePopupController extends BaseController {
    /**
     * Constructs a new TradePopupController.
     */
    public TradePopupController() {
    }

    /**
     * Popup root used for closing/removal.
     */
    @FXML
    private StackPane rootPane;

    /**
     * Color marker for the active player.
     */
    @FXML
    private Circle playerColorCircle;

    /**
     * Container for resources the active player wants to receive.
     */
    @FXML
    private HBox wantCardsContainer;

    /**
     * Container for resources the active player offers.
     */
    @FXML
    private HBox offerCardsContainer;

    // --- Buttons ---
    /**
     * Submit button for bank trades.
     */
    @FXML
    private Button tradeBankBtn;
    /**
     * Submit button for domestic player trades.
     */
    @FXML
    private Button tradePlayerBtn;

    /**
     * View model for the active player composing the offer.
     */
    private PlayerViewModel activePlayer;
    /**
     * Resource counts requested by the active player.
     */
    private final Map<ResourceType, Integer> wantSelection = new HashMap<>();
    /**
     * Resource counts offered by the active player.
     */
    private final Map<ResourceType, Integer> offerSelection = new HashMap<>();
    /**
     * Callback receiving submitted trade selections.
     */
    private TradeCallback callback;

    /**
     * Receives completed trade selections from the popup.
     */
    public interface TradeCallback {
        /**
         * On trade to bank.
         *
         * @param offer the offer
         * @param want  the want
         */
        void onTradeToBank(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want);

        /**
         * On trade to player.
         *
         * @param offer the offer
         * @param want  the want
         */
        void onTradeToPlayer(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want);

        /**
         * On closed.
         */
        void onClosed();
    }

    /**
     * Connects the popup to the current game view model and initializes the
     * active player's trade selections.
     *
     * @param gameVM   game view model containing the active player state
     * @param callback callback invoked when a bank/player trade is submitted
     */
    public void init(GameViewModel gameVM, TradeCallback callback) {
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

    /**
     * Refreshes rendered resource stacks and submit-button enabled states.
     */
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

    /**
     * Sums the selected resource counts.
     *
     * @param map resource counts to sum
     * @return total selected resource count
     */
    private int getSum(Map<ResourceType, Integer> map) {
        int sum = 0;
        for (int count : map.values()) {
            sum += count;
        }
        return sum;
    }

    // --- WANT Adjustments ---
    /**
     * Want kayu minus.
     */
    @FXML
    private void wantKayuMinus() {
        adjustSelection(wantSelection, ResourceType.WOOD, -1, 99);
    }

    /**
     * Want kayu plus.
     */
    @FXML
    private void wantKayuPlus() {
        adjustSelection(wantSelection, ResourceType.WOOD, 1, 99);
    }

    /**
     * Want batu minus.
     */
    @FXML
    private void wantBatuMinus() {
        adjustSelection(wantSelection, ResourceType.BRICK, -1, 99);
    }

    /**
     * Want batu plus.
     */
    @FXML
    private void wantBatuPlus() {
        adjustSelection(wantSelection, ResourceType.BRICK, 1, 99);
    }

    /**
     * Want gandum minus.
     */
    @FXML
    private void wantGandumMinus() {
        adjustSelection(wantSelection, ResourceType.GRAIN, -1, 99);
    }

    /**
     * Want gandum plus.
     */
    @FXML
    private void wantGandumPlus() {
        adjustSelection(wantSelection, ResourceType.GRAIN, 1, 99);
    }

    /**
     * Want bijih minus.
     */
    @FXML
    private void wantBijihMinus() {
        adjustSelection(wantSelection, ResourceType.ORE, -1, 99);
    }

    /**
     * Want bijih plus.
     */
    @FXML
    private void wantBijihPlus() {
        adjustSelection(wantSelection, ResourceType.ORE, 1, 99);
    }

    /**
     * Want pisang minus.
     */
    @FXML
    private void wantPisangMinus() {
        adjustSelection(wantSelection, ResourceType.BANANA, -1, 99);
    }

    /**
     * Want pisang plus.
     */
    @FXML
    private void wantPisangPlus() {
        adjustSelection(wantSelection, ResourceType.BANANA, 1, 99);
    }

    // --- OFFER Adjustments ---
    /**
     * Offer kayu minus.
     */
    @FXML
    private void offerKayuMinus() {
        adjustSelection(offerSelection, ResourceType.WOOD, -1, getMaxResource(ResourceType.WOOD));
    }

    /**
     * Offer kayu plus.
     */
    @FXML
    private void offerKayuPlus() {
        adjustSelection(offerSelection, ResourceType.WOOD, 1, getMaxResource(ResourceType.WOOD));
    }

    /**
     * Offer batu minus.
     */
    @FXML
    private void offerBatuMinus() {
        adjustSelection(offerSelection, ResourceType.BRICK, -1, getMaxResource(ResourceType.BRICK));
    }

    /**
     * Offer batu plus.
     */
    @FXML
    private void offerBatuPlus() {
        adjustSelection(offerSelection, ResourceType.BRICK, 1, getMaxResource(ResourceType.BRICK));
    }

    /**
     * Offer gandum minus.
     */
    @FXML
    private void offerGandumMinus() {
        adjustSelection(offerSelection, ResourceType.GRAIN, -1, getMaxResource(ResourceType.GRAIN));
    }

    /**
     * Offer gandum plus.
     */
    @FXML
    private void offerGandumPlus() {
        adjustSelection(offerSelection, ResourceType.GRAIN, 1, getMaxResource(ResourceType.GRAIN));
    }

    /**
     * Offer bijih minus.
     */
    @FXML
    private void offerBijihMinus() {
        adjustSelection(offerSelection, ResourceType.ORE, -1, getMaxResource(ResourceType.ORE));
    }

    /**
     * Offer bijih plus.
     */
    @FXML
    private void offerBijihPlus() {
        adjustSelection(offerSelection, ResourceType.ORE, 1, getMaxResource(ResourceType.ORE));
    }

    /**
     * Offer pisang minus.
     */
    @FXML
    private void offerPisangMinus() {
        adjustSelection(offerSelection, ResourceType.BANANA, -1, getMaxResource(ResourceType.BANANA));
    }

    /**
     * Offer pisang plus.
     */
    @FXML
    private void offerPisangPlus() {
        adjustSelection(offerSelection, ResourceType.BANANA, 1, getMaxResource(ResourceType.BANANA));
    }

    /**
     * Gets the max resource.
     *
     * @param type the type
     * @return the get max resource value
     */
    private int getMaxResource(ResourceType type) {
        if (activePlayer == null)
            return 0;
        return activePlayer.getResourceCount(type);
    }

    /**
     * Adjust selection.
     *
     * @param map    the map
     * @param type   the type
     * @param delta  the delta
     * @param maxVal the max val
     */
    private void adjustSelection(Map<ResourceType, Integer> map, ResourceType type, int delta, int maxVal) {
        int current = map.get(type);
        int next = current + delta;
        if (next >= 0 && next <= maxVal) {
            map.put(type, next);
            org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/trade-sfx.mp3");
            updateUI();
        }
    }

    /**
     * Handle trade bank.
     */
    @FXML
    private void handleTradeBank() {
        playClickSfx();
        if (callback != null) {
            callback.onTradeToBank(offerSelection, wantSelection);
        }
    }

    /**
     * Handle trade player.
     */
    @FXML
    private void handleTradePlayer() {
        playClickSfx();
        if (callback != null) {
            callback.onTradeToPlayer(offerSelection, wantSelection);
        }
    }

    /**
     * Handle close.
     */
    @FXML
    private void handleClose() {
        playClickSfx();
        if (callback != null) {
            callback.onClosed();
        }
        closePopup();
    }

    /**
     * Close popup.
     */
    private void closePopup() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
