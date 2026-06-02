package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.viewmodel.PlayerViewModel;

import java.util.HashMap;
import java.util.Map;

public class CounterOfferPopupController extends BaseController {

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
            Map<ResourceType, Integer> initialWantByProposer, // proposer's want is what counterPlayer is asked to GIVE
                                                              // (offer)
            Map<ResourceType, Integer> initialOfferByProposer, // proposer's offer is what counterPlayer will RECEIVE
                                                               // (want)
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

    private int getSum(Map<ResourceType, Integer> map) {
        int sum = 0;
        for (int count : map.values()) {
            sum += count;
        }
        return sum;
    }

    // --- WANT Adjustments (Proposer's Give, what CounterPlayer wants) ---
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

    // --- OFFER Adjustments (CounterPlayer's Give, so limited by CounterPlayer's
    // resources) ---
    @FXML
    private void offerKayuMinus() {
        adjustSelection(offerSelection, ResourceType.WOOD, -1, getMaxResourceCounterPlayer(ResourceType.WOOD));
    }

    @FXML
    private void offerKayuPlus() {
        adjustSelection(offerSelection, ResourceType.WOOD, 1, getMaxResourceCounterPlayer(ResourceType.WOOD));
    }

    @FXML
    private void offerBatuMinus() {
        adjustSelection(offerSelection, ResourceType.BRICK, -1,
                getMaxResourceCounterPlayer(ResourceType.BRICK));
    }

    @FXML
    private void offerBatuPlus() {
        adjustSelection(offerSelection, ResourceType.BRICK, 1, getMaxResourceCounterPlayer(ResourceType.BRICK));
    }

    @FXML
    private void offerGandumMinus() {
        adjustSelection(offerSelection, ResourceType.GRAIN, -1, getMaxResourceCounterPlayer(ResourceType.GRAIN));
    }

    @FXML
    private void offerGandumPlus() {
        adjustSelection(offerSelection, ResourceType.GRAIN, 1, getMaxResourceCounterPlayer(ResourceType.GRAIN));
    }

    @FXML
    private void offerBijihMinus() {
        adjustSelection(offerSelection, ResourceType.ORE, -1, getMaxResourceCounterPlayer(ResourceType.ORE));
    }

    @FXML
    private void offerBijihPlus() {
        adjustSelection(offerSelection, ResourceType.ORE, 1, getMaxResourceCounterPlayer(ResourceType.ORE));
    }

    @FXML
    private void offerPisangMinus() {
        adjustSelection(offerSelection, ResourceType.BANANA, -1, getMaxResourceCounterPlayer(ResourceType.BANANA));
    }

    @FXML
    private void offerPisangPlus() {
        adjustSelection(offerSelection, ResourceType.BANANA, 1, getMaxResourceCounterPlayer(ResourceType.BANANA));
    }

    private int getMaxResourceCounterPlayer(ResourceType type) {
        if (counterPlayer == null)
            return 0;
        return counterPlayer.getResourceCount(type);
    }

    // TODO: Unused method, bisa didelete kalau ga dipakai
    private int getMaxResourceProposer(ResourceType type) {
        if (proposerPlayer == null)
            return 0;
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
        playClickSfx();
        if (callback != null) {
            callback.onSubmit(offerSelection, wantSelection);
        }
        closePopup();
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
