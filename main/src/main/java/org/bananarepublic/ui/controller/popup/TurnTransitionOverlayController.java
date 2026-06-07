package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class TurnTransitionOverlayController {

    @FXML
    private StackPane rootPane;

    @FXML
    private ImageView bgImage;

    public void initialize() {
        if (rootPane != null && bgImage != null) {
            bgImage.fitWidthProperty().bind(rootPane.widthProperty());
            bgImage.fitHeightProperty().bind(rootPane.heightProperty());
        }
    }

    @FXML
    private Label titleLabel;

    @FXML
    private Label subtitleLabel;

    @FXML
    private Label waitingLabel;

    @FXML
    private Circle playerColorCircle;

    @FXML
    private Button readyBtn;

    private Runnable readyCallback;

    public void setup(String message, String playerName, String playerColorHex, Runnable readyCallback) {
        subtitleLabel.setText(message);
        waitingLabel.setText(playerName);
        this.readyCallback = readyCallback;

        if (playerColorHex != null && !playerColorHex.isEmpty()) {
            try {
                playerColorCircle.setFill(Color.web(playerColorHex));
                waitingLabel.setStyle(
                        "-fx-text-fill: " + playerColorHex + "; -fx-font-family: 'Cinzel Bold'; -fx-font-size: 18px;");
            } catch (Exception e) {
                playerColorCircle.setFill(Color.GRAY);
            }
        }
    }

    @FXML
    private void handleReady() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (readyCallback != null) {
            readyCallback.run();
        }
        closeOverlay();
    }

    private void closeOverlay() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
