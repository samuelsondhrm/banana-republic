package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Controller for the hotseat handoff overlay shown between player turns.
 */
public class TurnTransitionOverlayController {
    /**
     * Constructs a new TurnTransitionOverlayController.
     */
    public TurnTransitionOverlayController() {
    }

    /**
     * Overlay root used for sizing and closing.
     */
    @FXML
    private StackPane rootPane;

    /**
     * Background image stretched to the overlay root.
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
     * Main handoff title.
     */
    @FXML
    private Label titleLabel;

    /**
     * Instruction text for the handoff.
     */
    @FXML
    private Label subtitleLabel;

    /**
     * Label showing the player who should take the device.
     */
    @FXML
    private Label waitingLabel;

    /**
     * Color marker for the next player.
     */
    @FXML
    private Circle playerColorCircle;

    /**
     * Button confirming the next player is ready.
     */
    @FXML
    private Button readyBtn;

    /**
     * Callback invoked after the ready button is pressed.
     */
    private Runnable readyCallback;

    /**
     * Configures the handoff message, next player identity, and ready callback.
     *
     * @param message        instruction shown above the player name
     * @param playerName     player who should take control of the device
     * @param playerColorHex color used for the player marker
     * @param readyCallback  callback invoked when the player confirms readiness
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
     * Removes this overlay from its parent.
     */
    private void closeOverlay() {
        if (rootPane != null && rootPane.getParent() instanceof StackPane) {
            StackPane parent = (StackPane) rootPane.getParent();
            parent.getChildren().remove(rootPane);
        }
    }
}
