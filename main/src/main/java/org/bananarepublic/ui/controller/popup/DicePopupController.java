package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;

public class DicePopupController {

    @FXML
    private ComboBox<Integer> d1Combo;
    @FXML
    private ComboBox<Integer> d2Combo;

    private DicePopupListener listener;
    private Runnable closeCallback;

    public interface DicePopupListener {
        void onManualRoll(int d1, int d2);

        void onRandomRoll();
    }

    public void setListener(DicePopupListener listener) {
        this.listener = listener;
    }

    public void setCloseCallback(Runnable closeCallback) {
        this.closeCallback = closeCallback;
    }

    @FXML
    public void initialize() {
        d1Combo.getItems().addAll(1, 2, 3, 4, 5, 6);
        d1Combo.setValue(1);
        d2Combo.getItems().addAll(1, 2, 3, 4, 5, 6);
        d2Combo.setValue(1);
    }

    @FXML
    private void onOverlayClicked() {
        if (closeCallback != null)
            closeCallback.run();
    }

    @FXML
    private void onCancel() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (closeCallback != null)
            closeCallback.run();
    }

    @FXML
    private void onRandomRoll() {
        if (listener != null) {
            listener.onRandomRoll();
        }
        if (closeCallback != null)
            closeCallback.run();
    }

    @FXML
    private void onManualRoll() {
        if (listener != null) {
            listener.onManualRoll(d1Combo.getValue(), d2Combo.getValue());
        }
        if (closeCallback != null)
            closeCallback.run();
    }
}
