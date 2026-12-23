package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.core.card.KnightCard;
import org.bananarepublic.core.card.MonopolyCard;
import org.bananarepublic.core.card.VictoryPointCard;
import org.bananarepublic.core.card.RoadBuildingCard;
import org.bananarepublic.ui.util.CardUIHelper;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * DevCardPopupController represents the Development card hand popup controller class.
 */
public class DevCardPopupController {

    /**
     * Constructs a new DevCardPopupController.
     */
    public DevCardPopupController() {
    }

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
     * The cards container.
     */
    @FXML
    private javafx.scene.layout.HBox cardsContainer;

    /**
     * The close btn.
     */
    @FXML
    private Button closeBtn;

    /**
     * The player whose hand is shown.
     */
    private PlayerViewModel player;

    /**
     * Callback invoked when the user chooses to play a card.
     */
    private PlayCardCallback callback;

    /**
     * The root pane of the game screen, used to host follow-up popups.
     */
    private StackPane gameRootPane;

    /**
     * Invoked after a Knight card has been successfully played, so the caller
     * can switch the board into robber-moving mode.
     */
    private Runnable onKnightPlayed;

    /**
     * Invoked after a Road Building card has been successfully played, so the caller
     * can switch the board into free road placing mode.
     */
    private Runnable onRoadBuildingPlayed;

    /**
     * PlayCardCallback represents the callback invoked when a card is played.
     */
    public interface PlayCardCallback {
        /**
         * Plays the given development card.
         *
         * @param card the card to play
         * @return the engine response
         */
        Response<Void> onPlayCard(DevelopmentCard card);
    }

    /**
     * Initializes the popup with the player's hand and play callback.
     *
     * @param player               the player whose development cards are shown
     * @param callback             the callback used to play a card
     * @param gameRootPane         the game screen's root pane, used for follow-up popups
     * @param onKnightPlayed       callback run after a Knight card is successfully played
     * @param onRoadBuildingPlayed callback run after a Road Building card is successfully played
     */
    public void init(PlayerViewModel player, PlayCardCallback callback, StackPane gameRootPane,
            Runnable onKnightPlayed, Runnable onRoadBuildingPlayed) {
        this.player = player;
        this.callback = callback;
        this.gameRootPane = gameRootPane;
        this.onKnightPlayed = onKnightPlayed;
        this.onRoadBuildingPlayed = onRoadBuildingPlayed;
        renderCards();
    }

    /**
     * Renders the player's development cards.
     */
    private void renderCards() {
        cardsContainer.getChildren().clear();

        List<DevelopmentCard> cards = new ArrayList<>(player.getCorePlayer().getCards());
        if (cards.isEmpty()) {
            messageLabel.setText("YOU HAVE NO DEVELOPMENT CARDS.");
            return;
        }

        messageLabel.setText("YOUR DEVELOPMENT CARDS - PLAY AT MOST ONE PER TURN");
        for (DevelopmentCard card : cards) {
            cardsContainer.getChildren().add(createCardNode(card));
        }
    }

    /**
     * Creates the visual node for a single development card.
     *
     * @param card the card
     * @return the card node
     */
    private VBox createCardNode(DevelopmentCard card) {
        VBox cardBox = new VBox(4);
        cardBox.setAlignment(Pos.TOP_CENTER);
        cardBox.setPrefWidth(110);
        cardBox.setMaxWidth(110);
        cardBox.setPadding(new Insets(4));

        try {
            ImageView imgView = new ImageView(
                    new Image(getClass().getResourceAsStream(CardUIHelper.getDevCardImagePath(card))));
            imgView.setFitWidth(80);
            imgView.setFitHeight(115);
            imgView.setPreserveRatio(false);
            cardBox.getChildren().add(imgView);
        } catch (Exception ignored) {
        }

        Label nameLabel = new Label(card.getCardName());
        nameLabel.setWrapText(true);
        nameLabel.setStyle(
                "-fx-font-family: 'Cinzel Bold', 'Cinzel'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #3d2b1f; -fx-text-alignment: center;");
        nameLabel.setMaxWidth(110);

        Label descLabel = new Label(card.getDescription());
        descLabel.setWrapText(true);
        descLabel.setMaxHeight(75);
        descLabel.setStyle("-fx-font-size: 9px; -fx-text-fill: #3d2b1f; -fx-text-alignment: center;");
        descLabel.setMaxWidth(110);

        cardBox.getChildren().addAll(nameLabel, descLabel);

        if (card instanceof VictoryPointCard) {
            Label passiveLabel = new Label("PASSIVE");
            passiveLabel.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #6b4423;");
            cardBox.getChildren().add(passiveLabel);
        } else {
            Button playBtn = new Button("PLAY");
            playBtn.setStyle(
                    "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-family: 'Cinzel Bold', 'Cinzel'; -fx-font-size: 11px; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 6;");
            playBtn.setOnAction(e -> handlePlayCard(card));
            cardBox.getChildren().add(playBtn);
        }

        return cardBox;
    }

    /**
     * Handles a play card request.
     *
     * @param card the card to play
     */
    private void handlePlayCard(DevelopmentCard card) {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");

        if (card instanceof MonopolyCard) {
            showResourcePicker((MonopolyCard) card);
            return;
        }

        Response<Void> response = callback.onPlayCard(card);
        finishPlay(card, response);
    }

    /**
     * Shows the resource picker popup for a Monopoly card, then plays it with
     * the chosen resource type.
     *
     * @param card the Monopoly card being played
     */
    private void showResourcePicker(MonopolyCard card) {
        if (gameRootPane == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/popups/ResourcePickerPopup.fxml"));
            Parent popup = loader.load();

            ResourcePickerPopupController controller = loader.getController();
            controller.init("MONOPOLY: CHOOSE A RESOURCE TYPE TO MONOPOLIZE", chosenType -> {
                card.setChosenType(chosenType);
                Response<Void> response = callback.onPlayCard(card);
                finishPlay(card, response);
            });

            gameRootPane.getChildren().add(popup);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Finalizes the result of playing a card: updates the popup, and for Knight
     * cards triggers the robber-moving follow-up.
     *
     * @param card     the card that was played
     * @param response the response from the engine
     */
    private void finishPlay(DevelopmentCard card, Response<Void> response) {
        if (response.isSuccess()) {
            if (card instanceof KnightCard) {
                handleClose();
                if (onKnightPlayed != null) {
                    onKnightPlayed.run();
                }
                return;
            } else if (card instanceof RoadBuildingCard) {
                handleClose();
                if (onRoadBuildingPlayed != null) {
                    onRoadBuildingPlayed.run();
                }
                return;
            }
            renderCards();
        } else {
            messageLabel.setText(response.message());
        }
    }

    /**
     * Handles closing the popup.
     */
    @FXML
    private void handleClose() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
