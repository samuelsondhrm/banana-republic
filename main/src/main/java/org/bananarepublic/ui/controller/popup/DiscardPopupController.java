package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DiscardPopupController represents the Discard popup controller class.
 */
public class DiscardPopupController {

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;

    /**
     * The message label.
     */
    @FXML
    private Label messageLabel;

    /**
     * The slots container.
     */
    @FXML
    private HBox slotsContainer;

    /**
     * The hand cards container.
     */
    @FXML
    private HBox handCardsContainer;

    /**
     * The discard btn.
     */
    @FXML
    private Button discardBtn;

    /**
     * The player.
     */
    private PlayerViewModel player;
    /**
     * The target discard count.
     */
    private int targetDiscardCount;
    /**
     * The current selection.
     */
    private final Map<ResourceType, Integer> currentSelection = new HashMap<>();
    /**
     * The hand counts.
     */
    private final Map<ResourceType, Integer> handCounts = new HashMap<>();
    /**
     * The discarded cards list.
     */
    private final List<ResourceType> discardedCardsList = new ArrayList<>();
    /**
     * The callback.
     */
    private DiscardCallback callback;

    /**
     * DiscardCallback represents the Discard callback interface.
     */
    public interface DiscardCallback {
        /**
         * On discard selected.
         *
         * @param selection the selection
         */
        void onDiscardSelected(Map<ResourceType, Integer> selection);
    }

    /**
     * Init.
     *
     * @param player the player
     * @param callback the callback
     */
    public void init(PlayerViewModel player, DiscardCallback callback) {
        this.player = player;
        this.callback = callback;

        int totalCards = player.resourceCountProperty().get();
        this.targetDiscardCount = totalCards / 2;

        messageLabel.setText(String.format("YOU ROLLED A 7! YOU HAVE %d CARDS, YOU MUST DISCARD %d CARDS!",
                totalCards, targetDiscardCount));

        // Initialize maps and selection list
        discardedCardsList.clear();
        currentSelection.clear();
        handCounts.clear();
        for (ResourceType type : ResourceType.values()) {
            currentSelection.put(type, 0);
            handCounts.put(type, player.getResourceCount(type));
        }

        renderUI();
    }

    /**
     * Render ui.
     */
    private void renderUI() {
        renderSlots();
        renderHandDeck();

        // Discard button is only enabled when exactly targetDiscardCount cards are
        // selected
        discardBtn.setDisable(discardedCardsList.size() != targetDiscardCount);
    }

    /**
     * Render slots.
     */
    private void renderSlots() {
        slotsContainer.getChildren().clear();
        for (int i = 0; i < targetDiscardCount; i++) {
            if (i < discardedCardsList.size()) {
                ResourceType type = discardedCardsList.get(i);
                Node cardNode = createCardNode(type, false, 0);

                int slotIndex = i;
                cardNode.setOnMouseClicked(e -> handleSlotCardClick(slotIndex));

                slotsContainer.getChildren().add(cardNode);
            } else {
                slotsContainer.getChildren().add(createEmptySlot());
            }
        }
    }

    /**
     * Render hand deck.
     */
    private void renderHandDeck() {
        handCardsContainer.getChildren().clear();
        for (ResourceType type : ResourceType.values()) {
            int originalCount = player.getResourceCount(type);
            if (originalCount > 0) {
                int countInHand = handCounts.getOrDefault(type, 0);
                Node cardNode = createCardNode(type, true, countInHand);

                if (countInHand == 0) {
                    cardNode.setOpacity(0.4);
                    cardNode.setDisable(true);
                }

                handCardsContainer.getChildren().add(cardNode);
            }
        }
    }

    /**
     * Create empty slot.
     *
     * @return the create empty slot value
     */
    private StackPane createEmptySlot() {
        StackPane slot = new StackPane();
        slot.setPrefSize(50, 75);
        slot.setMaxSize(50, 75);
        slot.setMinSize(50, 75);
        slot.setStyle(
                "-fx-border-color: rgba(90, 60, 30, 0.5); -fx-border-style: dashed; -fx-border-width: 2; -fx-border-radius: 4; -fx-background-color: rgba(60, 40, 20, 0.15); -fx-background-radius: 4;");
        return slot;
    }

    /**
     * Create card node.
     *
     * @param type the type
     * @param isHandDeck the is hand deck
     * @param count the count
     * @return the create card node value
     */
    private Node createCardNode(ResourceType type, boolean isHandDeck, int count) {
        StackPane cardPane = new StackPane();
        cardPane.setPrefSize(50, 75);
        cardPane.setMaxSize(50, 75);
        cardPane.setMinSize(50, 75);
        cardPane.setStyle("-fx-cursor: hand;");

        String assetName = getAssetForType(type);
        try {
            javafx.scene.image.ImageView imgView = new javafx.scene.image.ImageView(
                    new javafx.scene.image.Image(getClass().getResourceAsStream("/assets/" + assetName)));
            imgView.setFitWidth(50);
            imgView.setFitHeight(75);
            cardPane.getChildren().add(imgView);
        } catch (Exception e) {
            Label fallbackLabel = new Label(type.name());
            fallbackLabel.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");
            cardPane.getChildren().add(fallbackLabel);
        }

        if (isHandDeck) {
            // Count badge at the top right
            Label badge = new Label(String.valueOf(count));
            badge.setPrefSize(20, 20);
            badge.setMinSize(20, 20);
            badge.setMaxSize(20, 20);
            badge.setAlignment(javafx.geometry.Pos.CENTER);
            badge.setStyle(
                    "-fx-background-color: #2b5c8f; -fx-text-fill: white; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: bold; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 1, 0, 0, 1);");

            StackPane.setAlignment(badge, javafx.geometry.Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new javafx.geometry.Insets(-6, -6, 0, 0));
            cardPane.getChildren().add(badge);

            cardPane.setOnMouseClicked(e -> handleHandCardClick(type));
        }

        return cardPane;
    }

    /**
     * Handle hand card click.
     *
     * @param type the type
     */
    private void handleHandCardClick(ResourceType type) {
        if (discardedCardsList.size() >= targetDiscardCount) {
            return;
        }

        int count = handCounts.getOrDefault(type, 0);
        if (count > 0) {
            handCounts.put(type, count - 1);
            currentSelection.put(type, currentSelection.getOrDefault(type, 0) + 1);
            discardedCardsList.add(type);
            renderUI();
        }
    }

    /**
     * Handle slot card click.
     *
     * @param index the index
     */
    private void handleSlotCardClick(int index) {
        if (index >= 0 && index < discardedCardsList.size()) {
            ResourceType type = discardedCardsList.remove(index);
            handCounts.put(type, handCounts.getOrDefault(type, 0) + 1);
            currentSelection.put(type, currentSelection.getOrDefault(type, 0) - 1);
            renderUI();
        }
    }

    /**
     * Gets the asset for type.
     *
     * @param type the type
     * @return the get asset for type value
     */
    private String getAssetForType(ResourceType type) {
        switch (type) {
            case WOOD:
                return "wood-card.png";
            case BRICK:
                return "brick-card.png";
            case GRAIN:
                return "wheat-card.png";
            case ORE:
                return "ore-card.png";
            case BANANA:
                return "banana-card.png";
            default:
                return "";
        }
    }

    /**
     * Handle discard.
     */
    @FXML
    private void handleDiscard() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (callback != null) {
            callback.onDiscardSelected(currentSelection);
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
