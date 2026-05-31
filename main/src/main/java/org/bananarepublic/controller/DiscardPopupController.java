package org.bananarepublic.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.bananarepublic.core.game.ResourceType;
import org.bananarepublic.viewmodel.PlayerViewModel;

import java.util.HashMap;
import java.util.Map;

public class DiscardPopupController {

    @FXML
    private StackPane rootPane;

    @FXML
    private Label messageLabel;

    @FXML
    private Label kayuCountLabel;
    @FXML
    private Label batuCountLabel;
    @FXML
    private Label gandumCountLabel;
    @FXML
    private Label bijihCountLabel;
    @FXML
    private Label pisangCountLabel;

    @FXML
    private Button kayuMinusBtn;
    @FXML
    private Button kayuPlusBtn;
    @FXML
    private Button batuMinusBtn;
    @FXML
    private Button batuPlusBtn;
    @FXML
    private Button gandumMinusBtn;
    @FXML
    private Button gandumPlusBtn;
    @FXML
    private Button bijihMinusBtn;
    @FXML
    private Button bijihPlusBtn;
    @FXML
    private Button pisangMinusBtn;
    @FXML
    private Button pisangPlusBtn;

    @FXML
    private Button discardBtn;

    private PlayerViewModel player;
    private int targetDiscardCount;
    private final Map<ResourceType, Integer> currentSelection = new HashMap<>();
    private DiscardCallback callback;

    public interface DiscardCallback {
        void onDiscardSelected(Map<ResourceType, Integer> selection);
    }

    public void init(PlayerViewModel player, DiscardCallback callback) {
        this.player = player;
        this.callback = callback;

        int totalCards = player.resourceCountProperty().get();
        this.targetDiscardCount = totalCards / 2;

        messageLabel.setText(String.format("YOU ROLLED A 7! YOU HAVE %d CARDS, YOU MUST DISCARD %d CARDS!", 
                totalCards, targetDiscardCount));

        for (ResourceType type : ResourceType.values()) {
            currentSelection.put(type, 0);
        }

        updateUI();
    }

    private void updateUI() {
        kayuCountLabel.setText(String.valueOf(currentSelection.get(ResourceType.KAYU)));
        batuCountLabel.setText(String.valueOf(currentSelection.get(ResourceType.BATU_BATA)));
        gandumCountLabel.setText(String.valueOf(currentSelection.get(ResourceType.GANDUM)));
        bijihCountLabel.setText(String.valueOf(currentSelection.get(ResourceType.BIJIH)));
        pisangCountLabel.setText(String.valueOf(currentSelection.get(ResourceType.PISANG)));

        // Disable buttons appropriately
        kayuMinusBtn.setDisable(currentSelection.get(ResourceType.KAYU) == 0);
        kayuPlusBtn.setDisable(currentSelection.get(ResourceType.KAYU) >= player.getResourceCount(ResourceType.KAYU));

        batuMinusBtn.setDisable(currentSelection.get(ResourceType.BATU_BATA) == 0);
        batuPlusBtn.setDisable(currentSelection.get(ResourceType.BATU_BATA) >= player.getResourceCount(ResourceType.BATU_BATA));

        gandumMinusBtn.setDisable(currentSelection.get(ResourceType.GANDUM) == 0);
        gandumPlusBtn.setDisable(currentSelection.get(ResourceType.GANDUM) >= player.getResourceCount(ResourceType.GANDUM));

        bijihMinusBtn.setDisable(currentSelection.get(ResourceType.BIJIH) == 0);
        bijihPlusBtn.setDisable(currentSelection.get(ResourceType.BIJIH) >= player.getResourceCount(ResourceType.BIJIH));

        pisangMinusBtn.setDisable(currentSelection.get(ResourceType.PISANG) == 0);
        pisangPlusBtn.setDisable(currentSelection.get(ResourceType.PISANG) >= player.getResourceCount(ResourceType.PISANG));

        int selectedTotal = getSelectedTotal();
        discardBtn.setDisable(selectedTotal != targetDiscardCount);
    }

    private int getSelectedTotal() {
        int sum = 0;
        for (int count : currentSelection.values()) {
            sum += count;
        }
        return sum;
    }

    @FXML
    private void handleKayuMinus() {
        adjustSelection(ResourceType.KAYU, -1);
    }

    @FXML
    private void handleKayuPlus() {
        adjustSelection(ResourceType.KAYU, 1);
    }

    @FXML
    private void handleBatuMinus() {
        adjustSelection(ResourceType.BATU_BATA, -1);
    }

    @FXML
    private void handleBatuPlus() {
        adjustSelection(ResourceType.BATU_BATA, 1);
    }

    @FXML
    private void handleGandumMinus() {
        adjustSelection(ResourceType.GANDUM, -1);
    }

    @FXML
    private void handleGandumPlus() {
        adjustSelection(ResourceType.GANDUM, 1);
    }

    @FXML
    private void handleBijihMinus() {
        adjustSelection(ResourceType.BIJIH, -1);
    }

    @FXML
    private void handleBijihPlus() {
        adjustSelection(ResourceType.BIJIH, 1);
    }

    @FXML
    private void handlePisangMinus() {
        adjustSelection(ResourceType.PISANG, -1);
    }

    @FXML
    private void handlePisangPlus() {
        adjustSelection(ResourceType.PISANG, 1);
    }

    private void adjustSelection(ResourceType type, int delta) {
        int current = currentSelection.get(type);
        currentSelection.put(type, current + delta);
        updateUI();
    }

    @FXML
    private void handleDiscard() {
        if (callback != null) {
            callback.onDiscardSelected(currentSelection);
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
