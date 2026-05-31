package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.bananarepublic.core.game.ResourceType;
import org.bananarepublic.viewmodel.PlayerViewModel;

import java.util.HashMap;
import java.util.Map;

public class CounterOfferPopupController {

    @FXML
    private StackPane rootPane;

    // --- WANT Count Labels ---
    @FXML private Label wantKayuLabel;
    @FXML private Label wantBatuLabel;
    @FXML private Label wantGandumLabel;
    @FXML private Label wantBijihLabel;
    @FXML private Label wantPisangLabel;

    // --- OFFER Count Labels ---
    @FXML private Label offerKayuLabel;
    @FXML private Label offerBatuLabel;
    @FXML private Label offerGandumLabel;
    @FXML private Label offerBijihLabel;
    @FXML private Label offerPisangLabel;

    @FXML private Button submitBtn;

    private PlayerViewModel counterPlayer; // the player making the counter offer (original responder)
    private final Map<ResourceType, Integer> wantSelection = new HashMap<>();
    private final Map<ResourceType, Integer> offerSelection = new HashMap<>();
    private CounterOfferCallback callback;

    public interface CounterOfferCallback {
        void onSubmit(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want);
        void onClosed();
    }

    public void init(PlayerViewModel counterPlayer, 
                     Map<ResourceType, Integer> initialWantByProposer, // proposer's want is what counterPlayer is asked to GIVE (offer)
                     Map<ResourceType, Integer> initialOfferByProposer, // proposer's offer is what counterPlayer will RECEIVE (want)
                     CounterOfferCallback callback) {
        this.counterPlayer = counterPlayer;
        this.callback = callback;

        // Initialize selections pre-filled with swapped values
        for (ResourceType type : ResourceType.values()) {
            this.offerSelection.put(type, initialWantByProposer.getOrDefault(type, 0));
            this.wantSelection.put(type, initialOfferByProposer.getOrDefault(type, 0));
        }

        updateUI();
    }

    private void updateUI() {
        wantKayuLabel.setText(String.valueOf(wantSelection.get(ResourceType.KAYU)));
        wantBatuLabel.setText(String.valueOf(wantSelection.get(ResourceType.BATU_BATA)));
        wantGandumLabel.setText(String.valueOf(wantSelection.get(ResourceType.GANDUM)));
        wantBijihLabel.setText(String.valueOf(wantSelection.get(ResourceType.BIJIH)));
        wantPisangLabel.setText(String.valueOf(wantSelection.get(ResourceType.PISANG)));

        offerKayuLabel.setText(String.valueOf(offerSelection.get(ResourceType.KAYU)));
        offerBatuLabel.setText(String.valueOf(offerSelection.get(ResourceType.BATU_BATA)));
        offerGandumLabel.setText(String.valueOf(offerSelection.get(ResourceType.GANDUM)));
        offerBijihLabel.setText(String.valueOf(offerSelection.get(ResourceType.BIJIH)));
        offerPisangLabel.setText(String.valueOf(offerSelection.get(ResourceType.PISANG)));

        int wantTotal = getSum(wantSelection);
        int offerTotal = getSum(offerSelection);

        submitBtn.setDisable(wantTotal == 0 || offerTotal == 0);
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
        if (counterPlayer == null) return 0;
        return counterPlayer.getResourceCount(type);
    }

    private void adjustSelection(Map<ResourceType, Integer> map, ResourceType type, int delta, int maxVal) {
        int current = map.get(type);
        int next = current + delta;
        if (next >= 0 && next <= maxVal) {
            map.put(type, next);
            updateUI();
        }
    }

    @FXML
    private void handleSubmit() {
        if (callback != null) {
            callback.onSubmit(offerSelection, wantSelection);
        }
        closePopup();
    }

    @FXML
    private void handleClose() {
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
