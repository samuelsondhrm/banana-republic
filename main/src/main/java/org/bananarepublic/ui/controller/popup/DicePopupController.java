package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;

/**
 * DicePopupController represents the Dice popup controller class.
 */
public class DicePopupController {

    /**
     * The d1 combo.
     */
    @FXML
    private ComboBox<Integer> d1Combo;
    /**
     * The d2 combo.
     */
    @FXML
    private ComboBox<Integer> d2Combo;

    /**
     * The listener.
     */
    private DicePopupListener listener;
    /**
     * The close callback.
     */
    private Runnable closeCallback;

    /**
     * DicePopupListener represents the Dice popup listener interface.
     */
    public interface DicePopupListener {
        /**
         * On manual roll.
         *
         * @param d1 the d1
         * @param d2 the d2
         */
        void onManualRoll(int d1, int d2);

        /**
         * On random roll.
         */
        void onRandomRoll();
    }

    /**
     * Sets the listener.
     *
     * @param listener the listener
     */
    public void setListener(DicePopupListener listener) {
        this.listener = listener;
    }

    /**
     * Sets the close callback.
     *
     * @param closeCallback the close callback
     */
    public void setCloseCallback(Runnable closeCallback) {
        this.closeCallback = closeCallback;
    }

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        d1Combo.getItems().addAll(1, 2, 3, 4, 5, 6);
        d1Combo.setValue(1);
        d2Combo.getItems().addAll(1, 2, 3, 4, 5, 6);
        d2Combo.setValue(1);
    }

    /**
     * On overlay clicked.
     */
    @FXML
    private void onOverlayClicked() {
        if (closeCallback != null)
            closeCallback.run();
    }

    /**
     * On cancel.
     */
    @FXML
    private void onCancel() {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (closeCallback != null)
            closeCallback.run();
    }

    /**
     * On random roll.
     */
    @FXML
    private void onRandomRoll() {
        if (listener != null) {
            listener.onRandomRoll();
        }
        if (closeCallback != null)
            closeCallback.run();
    }

    /**
     * On manual roll.
     */
    @FXML
    private void onManualRoll() {
        if (listener != null) {
            listener.onManualRoll(d1Combo.getValue(), d2Combo.getValue());
        }
        if (closeCallback != null)
            closeCallback.run();
    }
}
