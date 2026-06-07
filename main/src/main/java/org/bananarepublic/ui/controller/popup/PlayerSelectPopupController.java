package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

import java.util.List;

/**
 * PlayerSelectPopupController represents the Player select popup controller class.
 */
public class PlayerSelectPopupController {

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;

    /**
     * The players container.
     */
    @FXML
    private HBox playersContainer;

    /**
     * The confirm button.
     */
    @FXML
    private Button confirmButton;

    /**
     * The close callback.
     */
    private Runnable closeCallback;
    /**
     * The selection callback.
     */
    private PlayerSelectionCallback selectionCallback;
    /**
     * The selected player.
     */
    private PlayerViewModel selectedPlayer = null;

    /**
     * PlayerSelectionCallback represents the Player selection callback interface.
     */
    public interface PlayerSelectionCallback {
        /**
         * On player selected.
         *
         * @param player the player
         */
        void onPlayerSelected(PlayerViewModel player);
    }

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        // Change checkmark button opacity to look disabled when disable = true
        confirmButton.disableProperty().addListener((obs, old, newVal) -> {
            confirmButton.setOpacity(newVal ? 0.5 : 1.0);
        });
        confirmButton.setOpacity(0.5); // Initial state
    }

    /**
     * Sets the close callback.
     *
     * @param callback the callback
     */
    public void setCloseCallback(Runnable callback) {
        this.closeCallback = callback;
    }

    /**
     * Sets the selection callback.
     *
     * @param callback the callback
     */
    public void setSelectionCallback(PlayerSelectionCallback callback) {
        this.selectionCallback = callback;
    }

    /**
     * Sets the players.
     *
     * @param players the players
     */
    public void setPlayers(List<PlayerViewModel> players) {
        playersContainer.getChildren().clear();
        selectedPlayer = null;
        confirmButton.setDisable(true);

        for (PlayerViewModel player : players) {
            VBox playerBox = new VBox(8);
            playerBox.setAlignment(Pos.CENTER);
            playerBox.setCursor(Cursor.HAND);

            Circle avatar = new Circle(24);
            try {
                avatar.setFill(Color.web(player.colorIdProperty().get()));
            } catch (Exception e) {
                avatar.setFill(Color.GRAY);
            }
            avatar.setStroke(Color.web("#3d2b1f"));
            avatar.setStrokeWidth(2.5);
            avatar.setEffect(new DropShadow(javafx.scene.effect.BlurType.THREE_PASS_BOX, Color.web("rgba(0,0,0,0.35)"),
                    4.0, 0.0, 0.0, 2.0));

            Label nameLabel = new Label(player.nameProperty().get());
            nameLabel.setStyle(
                    "-fx-font-family: 'Cinzel Bold', 'Cinzel'; -fx-font-size: 13px; -fx-text-fill: #3d2b1f; -fx-font-weight: bold;");

            playerBox.getChildren().addAll(avatar, nameLabel);

            playerBox.setOnMouseClicked(e -> {
                selectPlayer(playerBox, avatar, player);
            });

            playersContainer.getChildren().add(playerBox);
        }
    }

    /**
     * Select player.
     *
     * @param playerBox the player box
     * @param avatar the avatar
     * @param player the player
     */
    private void selectPlayer(VBox playerBox, Circle avatar, PlayerViewModel player) {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        this.selectedPlayer = player;
        confirmButton.setDisable(false);

        // Reset stroke/effects for all avatars in container
        for (javafx.scene.Node node : playersContainer.getChildren()) {
            if (node instanceof VBox) {
                VBox box = (VBox) node;
                if (!box.getChildren().isEmpty() && box.getChildren().get(0) instanceof Circle) {
                    Circle c = (Circle) box.getChildren().get(0);
                    c.setStroke(Color.web("#3d2b1f"));
                    c.setStrokeWidth(2.5);
                    c.setEffect(new DropShadow(javafx.scene.effect.BlurType.THREE_PASS_BOX,
                            Color.web("rgba(0,0,0,0.35)"), 4.0, 0.0, 0.0, 2.0));
                }
            }
        }

        // Highlight selected avatar with thick white stroke and glow
        avatar.setStroke(Color.WHITE);
        avatar.setStrokeWidth(4.0);

        DropShadow glow = new DropShadow();
        glow.setColor(Color.WHITE);
        glow.setRadius(12);
        avatar.setEffect(glow);
    }

    /**
     * Handle confirm click.
     */
    @FXML
    private void handleConfirmClick() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (selectedPlayer != null && selectionCallback != null) {
            selectionCallback.onPlayerSelected(selectedPlayer);
        }
        closePopup();
    }

    /**
     * Handle close.
     */
    @FXML
    private void handleClose() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (closeCallback != null) {
            closeCallback.run();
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
