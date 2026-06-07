package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.scene.effect.DropShadow;
import javafx.geometry.Pos;
import javafx.scene.Cursor;

import java.util.List;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

/**
 * StealPopupController represents the Steal popup controller class.
 */
public class StealPopupController {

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

        for (PlayerViewModel player : players) {
            VBox playerBox = new VBox(10);
            playerBox.setAlignment(Pos.TOP_CENTER);
            playerBox.setCursor(Cursor.HAND);

            Circle avatar = new Circle(25);
            try {
                avatar.setFill(Color.web(player.colorIdProperty().get()));
            } catch (Exception e) {
                avatar.setFill(Color.GRAY);
            }
            avatar.setStroke(Color.BLACK);
            avatar.setStrokeWidth(2);

            Label nameLabel = new Label(player.nameProperty().get());
            nameLabel.setStyle(
                    "-fx-font-family: 'Cinzel'; -fx-font-size: 16px; -fx-text-fill: #3d2b1f; -fx-font-weight: bold;");

            Label resourceLabel = new Label(player.resourceCountProperty().get() + " cards");
            resourceLabel.setStyle("-fx-font-family: 'Cinzel'; -fx-font-size: 13px; -fx-text-fill: #6b4c2a;");

            playerBox.getChildren().addAll(avatar, nameLabel, resourceLabel);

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

        for (javafx.scene.Node node : playersContainer.getChildren()) {
            if (node instanceof VBox) {
                VBox box = (VBox) node;
                if (!box.getChildren().isEmpty() && box.getChildren().get(0) instanceof Circle) {
                    Circle c = (Circle) box.getChildren().get(0);
                    c.setStroke(Color.BLACK);
                    c.setStrokeWidth(2);
                    c.setEffect(null);
                }
            }
        }

        avatar.setStroke(Color.WHITE);
        avatar.setStrokeWidth(4);
        DropShadow glow = new DropShadow();
        glow.setColor(Color.WHITE);
        glow.setRadius(10);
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
        if (closeCallback != null) {
            closeCallback.run();
        }
    }
}
