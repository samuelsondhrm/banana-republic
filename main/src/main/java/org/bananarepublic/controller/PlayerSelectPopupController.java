package org.bananarepublic.controller;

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
import org.bananarepublic.viewmodel.PlayerViewModel;

import java.util.List;

public class PlayerSelectPopupController {

    @FXML
    private StackPane rootPane;

    @FXML
    private HBox playersContainer;

    @FXML
    private Button confirmButton;

    private Runnable closeCallback;
    private PlayerSelectionCallback selectionCallback;
    private PlayerViewModel selectedPlayer = null;

    public interface PlayerSelectionCallback {
        void onPlayerSelected(PlayerViewModel player);
    }

    @FXML
    public void initialize() {
        // Change checkmark button opacity to look disabled when disable = true
        confirmButton.disableProperty().addListener((obs, old, newVal) -> {
            confirmButton.setOpacity(newVal ? 0.5 : 1.0);
        });
        confirmButton.setOpacity(0.5); // Initial state
    }

    public void setCloseCallback(Runnable callback) {
        this.closeCallback = callback;
    }

    public void setSelectionCallback(PlayerSelectionCallback callback) {
        this.selectionCallback = callback;
    }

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
            avatar.setEffect(new DropShadow(javafx.scene.effect.BlurType.THREE_PASS_BOX, Color.web("rgba(0,0,0,0.35)"), 4.0, 0.0, 0.0, 2.0));
            
            Label nameLabel = new Label(player.nameProperty().get());
            nameLabel.setStyle("-fx-font-family: 'Cinzel Bold', 'Cinzel'; -fx-font-size: 13px; -fx-text-fill: #3d2b1f; -fx-font-weight: bold;");
            
            playerBox.getChildren().addAll(avatar, nameLabel);
            
            playerBox.setOnMouseClicked(e -> {
                selectPlayer(playerBox, avatar, player);
            });
            
            playersContainer.getChildren().add(playerBox);
        }
    }

    private void selectPlayer(VBox playerBox, Circle avatar, PlayerViewModel player) {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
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
                    c.setEffect(new DropShadow(javafx.scene.effect.BlurType.THREE_PASS_BOX, Color.web("rgba(0,0,0,0.35)"), 4.0, 0.0, 0.0, 2.0));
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

    @FXML
    private void handleConfirmClick() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (selectedPlayer != null && selectionCallback != null) {
            selectionCallback.onPlayerSelected(selectedPlayer);
        }
        closePopup();
    }

    @FXML
    private void handleClose() {
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (closeCallback != null) {
            closeCallback.run();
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
