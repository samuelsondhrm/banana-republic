package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * TurnTransitionOverlayController represents the Turn transition overlay
 * controller class.
 */
public class TurnTransitionOverlayController {
    /**
     * Constructs a new TurnTransitionOverlayController.
     */
    public TurnTransitionOverlayController() {
    }

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;

    /**
     * The bg image.
     */
    @FXML
    private ImageView bgImage;

    /**
     * Initialize.
     */
    public void initialize() {
        if (rootPane != null && bgImage != null) {
            bgImage.fitWidthProperty().bind(rootPane.widthProperty());
            bgImage.fitHeightProperty().bind(rootPane.heightProperty());
        }
    }

    /**
     * The title label.
     */
    @FXML
    private Label titleLabel;

    /**
     * The subtitle label.
     */
    @FXML
    private Label subtitleLabel;

    /**
     * The waiting label.
     */
    @FXML
    private Label waitingLabel;

    /**
     * The player color circle.
     */
    @FXML
    private Circle playerColorCircle;

    /**
     * The ready btn.
     */
    @FXML
    private Button readyBtn;

    /**
     * The ready callback.
     */
    private Runnable readyCallback;

    /**
     * Setup.
     *
     * @param message        the message
     * @param playerName     the player name
     * @param playerColorHex the player color hex
     * @param readyCallback  the ready callback
     */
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

    /**
     * Handle ready.
     */
    @FXML
    private void handleReady() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (readyCallback != null) {
            readyCallback.run();
        }
        closeOverlay();
    }

    /**
     * Close overlay.
     */
    private void closeOverlay() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
