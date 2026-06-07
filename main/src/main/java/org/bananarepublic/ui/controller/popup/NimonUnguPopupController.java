package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class NimonUnguPopupController {

    @FXML
    private StackPane rootPane;

    @FXML
    private Button okButton;

    private Runnable closeCallback;
    private Runnable onOkCallback;

    public void setCloseCallback(Runnable callback) {
        this.closeCallback = callback;
    }

    public void setOnOkCallback(Runnable callback) {
        this.onOkCallback = callback;
    }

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
