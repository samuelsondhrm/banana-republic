package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * NimonUnguPopupController represents the Nimon ungu popup controller class.
 */
public class NimonUnguPopupController {
    /**
     * Constructs a new NimonUnguPopupController.
     */
    public NimonUnguPopupController() {
    }

    /**
     * The root pane.
     */
    @FXML
    private StackPane rootPane;

    /**
     * The ok button.
     */
    @FXML
    private Button okButton;

    /**
     * The message label.
     */
    @FXML
    private Label messageLabel;

    /**
     * The title label.
     */
    @FXML
    private Label titleLabel;

    /**
     * The picture next to the message.
     */
    @FXML
    private ImageView pictureView;

    /**
     * Sets the header, for messages that are not about the purple nimon.
     *
     * @param title     the title
     * @param imagePath the image resource path
     */
    public void setHeader(String title, String imagePath) {
        titleLabel.setText(title);
        pictureView.setImage(new Image(getClass().getResourceAsStream(imagePath)));
    }

    /**
     * The close callback.
     */
    private Runnable closeCallback;
    /**
     * The on ok callback.
     */
    private Runnable onOkCallback;

    /**
     * Sets the close callback.
     *
     * @param callback the callback
     */
    public void setCloseCallback(Runnable callback) {
        this.closeCallback = callback;
    }

    /**
     * Sets the on ok callback.
     *
     * @param callback the callback
     */
    public void setOnOkCallback(Runnable callback) {
        this.onOkCallback = callback;
    }

    /**
     * Sets the message text.
     *
     * @param message the message
     */
    public void setMessage(String message) {
        if (messageLabel != null) {
            messageLabel.setText(message);
        }
    }

    /**
     * Handle ok click.
     */
    @FXML
    private void handleOkClick() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (onOkCallback != null) {
            onOkCallback.run();
        }
        if (closeCallback != null) {
            closeCallback.run();
        }
    }
}
