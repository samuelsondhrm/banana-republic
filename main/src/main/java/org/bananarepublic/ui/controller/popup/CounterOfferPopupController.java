package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.ui.controller.base.BaseController;
import org.bananarepublic.ui.util.CardUIHelper;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

import java.util.HashMap;
import java.util.Map;

/**
 * CounterOfferPopupController represents the Counter offer popup controller class.
 */
public class CounterOfferPopupController extends BaseController {

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;

    /**
     * The counter player circle.
     */
    @FXML
    private Circle counterPlayerCircle;

    /**
     * The proposer player circle.
     */
    @FXML
    private Circle proposerPlayerCircle;

    /**
     * The want cards container.
     */
    @FXML
    private HBox wantCardsContainer;

    /**
     * The offer cards container.
     */
    @FXML
    private HBox offerCardsContainer;

    /**
     * The submit btn.
     */
    @FXML
    private Button submitBtn;

    /**
     * The counter player.
     */
    private PlayerViewModel counterPlayer; // the player making the counter offer
    /**
     * The want selection.
     */
    private final Map<ResourceType, Integer> wantSelection = new HashMap<>();
    /**
     * The offer selection.
     */
    private final Map<ResourceType, Integer> offerSelection = new HashMap<>();
    /**
     * The callback.
     */
    private CounterOfferCallback callback;

    /**
     * CounterOfferCallback represents the Counter offer callback interface.
     */
    public interface CounterOfferCallback {
        /**
         * On submit.
         *
         * @param offer the offer
         * @param want the want
         */
        void onSubmit(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want);

        /**
         * On closed.
         */
        void onClosed();
    }

    /**
     * Init.
     *
     * @param counterPlayer the counter player
     * @param proposerPlayer the proposer player
     * @param initialWantByProposer the initial want by proposer
     * @param initialOfferByProposer the initial offer by proposer
     * @param callback the callback
     */
    public void init(PlayerViewModel counterPlayer,
            PlayerViewModel proposerPlayer,
            Map<ResourceType, Integer> initialWantByProposer, // proposer's want is what counterPlayer is asked to GIVE
                                                              // (offer)
            Map<ResourceType, Integer> initialOfferByProposer, // proposer's offer is what counterPlayer will RECEIVE
                                                               // (want)
            CounterOfferCallback callback) {
        this.counterPlayer = counterPlayer;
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

    /**
     * Update ui.
     */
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

        if (wantCardsContainer != null) {
            wantCardsContainer.getChildren().clear();
            for (ResourceType type : ResourceType.values()) {
                int count = wantSelection.getOrDefault(type, 0);
                if (count > 0) {
                    wantCardsContainer.getChildren().add(CardUIHelper.buildCardStack(type, count, 35, 50));
                }
            }
        }
        if (offerCardsContainer != null) {
            offerCardsContainer.getChildren().clear();
            for (ResourceType type : ResourceType.values()) {
                int count = offerSelection.getOrDefault(type, 0);
                if (count > 0) {
                    offerCardsContainer.getChildren().add(CardUIHelper.buildCardStack(type, count, 35, 50));
                }
            }
        }
    }

    /**
     * Gets the sum.
     *
     * @param map the map
     * @return the get sum value
     */
    private int getSum(Map<ResourceType, Integer> map) {
        int sum = 0;
        for (int count : map.values()) {
            sum += count;
        }
        return sum;
    }

    // --- WANT Adjustments (Proposer's Give, what CounterPlayer wants) ---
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

    // --- OFFER Adjustments (CounterPlayer's Give, so limited by CounterPlayer's
    // resources) ---
    /**
     * Offer kayu minus.
     */
    @FXML
    private void offerKayuMinus() {
        adjustSelection(offerSelection, ResourceType.WOOD, -1, getMaxResourceCounterPlayer(ResourceType.WOOD));
    }

    /**
     * Offer kayu plus.
     */
    @FXML
    private void offerKayuPlus() {
        adjustSelection(offerSelection, ResourceType.WOOD, 1, getMaxResourceCounterPlayer(ResourceType.WOOD));
    }

    /**
     * Offer batu minus.
     */
    @FXML
    private void offerBatuMinus() {
        adjustSelection(offerSelection, ResourceType.BRICK, -1,
                getMaxResourceCounterPlayer(ResourceType.BRICK));
    }

    /**
     * Offer batu plus.
     */
    @FXML
    private void offerBatuPlus() {
        adjustSelection(offerSelection, ResourceType.BRICK, 1, getMaxResourceCounterPlayer(ResourceType.BRICK));
    }

    /**
     * Offer gandum minus.
     */
    @FXML
    private void offerGandumMinus() {
        adjustSelection(offerSelection, ResourceType.GRAIN, -1, getMaxResourceCounterPlayer(ResourceType.GRAIN));
    }

    /**
     * Offer gandum plus.
     */
    @FXML
    private void offerGandumPlus() {
        adjustSelection(offerSelection, ResourceType.GRAIN, 1, getMaxResourceCounterPlayer(ResourceType.GRAIN));
    }

    /**
     * Offer bijih minus.
     */
    @FXML
    private void offerBijihMinus() {
        adjustSelection(offerSelection, ResourceType.ORE, -1, getMaxResourceCounterPlayer(ResourceType.ORE));
    }

    /**
     * Offer bijih plus.
     */
    @FXML
    private void offerBijihPlus() {
        adjustSelection(offerSelection, ResourceType.ORE, 1, getMaxResourceCounterPlayer(ResourceType.ORE));
    }

    /**
     * Offer pisang minus.
     */
    @FXML
    private void offerPisangMinus() {
        adjustSelection(offerSelection, ResourceType.BANANA, -1, getMaxResourceCounterPlayer(ResourceType.BANANA));
    }

    /**
     * Offer pisang plus.
     */
    @FXML
    private void offerPisangPlus() {
        adjustSelection(offerSelection, ResourceType.BANANA, 1, getMaxResourceCounterPlayer(ResourceType.BANANA));
    }

    /**
     * Gets the max resource counter player.
     *
     * @param type the type
     * @return the get max resource counter player value
     */
    private int getMaxResourceCounterPlayer(ResourceType type) {
        if (counterPlayer == null)
            return 0;
        return counterPlayer.getResourceCount(type);
    }

    /**
     * Adjust selection.
     *
     * @param map the map
     * @param type the type
     * @param delta the delta
     * @param maxVal the max val
     */
    private void adjustSelection(Map<ResourceType, Integer> map, ResourceType type, int delta, int maxVal) {
        int current = map.getOrDefault(type, 0);
        int next = current + delta;
        if (next >= 0 && next <= maxVal) {
            map.put(type, next);
            org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/trade-sfx.mp3");
            updateUI();
        }
    }

    /**
     * Handle submit.
     */
    @FXML
    private void handleSubmit() {
        playClickSfx();
        if (callback != null) {
            callback.onSubmit(offerSelection, wantSelection);
        }
        closePopup();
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
