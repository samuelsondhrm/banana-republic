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
            nameLabel.setStyle("-fx-font-family: 'Cinzel'; -fx-font-size: 16px; -fx-text-fill: #3d2b1f; -fx-font-weight: bold;");
            
            playerBox.getChildren().addAll(avatar, nameLabel);
            
            playerBox.setOnMouseClicked(e -> {
                selectPlayer(playerBox, avatar, player);
            });
            
            playersContainer.getChildren().add(playerBox);
        }
    }

    private void selectPlayer(VBox playerBox, Circle avatar, PlayerViewModel player) {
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

    @FXML
    private void handleConfirmClick() {
        if (selectedPlayer != null && selectionCallback != null) {
            selectionCallback.onPlayerSelected(selectedPlayer);
        }
        closePopup();
    }

    @FXML
    private void handleClose() {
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
