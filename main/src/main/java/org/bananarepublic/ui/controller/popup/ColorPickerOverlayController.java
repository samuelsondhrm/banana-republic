package org.bananarepublic.ui.controller.popup;

import javafx.fxml.FXML;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;

import java.util.Set;
import java.util.function.Consumer;

/**
 * ColorPickerOverlayController represents the Color picker overlay controller
 * class.
 */
public class ColorPickerOverlayController {
    /**
     * Constructs a new ColorPickerOverlayController.
     */
    public ColorPickerOverlayController() {
    }

    /**
     * The color red.
     */
    @FXML
    private Circle colorRed;
    /**
     * The color blue.
     */
    @FXML
    private Circle colorBlue;
    /**
     * The color orange.
     */
    @FXML
    private Circle colorOrange;
    /**
     * The color green.
     */
    @FXML
    private Circle colorGreen;

    /**
     * The on color picked.
     */
    private Consumer<Color> onColorPicked;

    /**
     * Init.
     *
     * @param usedColors    the used colors
     * @param onColorPicked the on color picked
     */
    public void init(Set<Color> usedColors, Consumer<Color> onColorPicked) {
        this.onColorPicked = onColorPicked;

        colorRed.setDisable(usedColors.contains(Color.web("#C0392B")));
        colorRed.setOpacity(colorRed.isDisabled() ? 0.3 : 1.0);

        colorBlue.setDisable(usedColors.contains(Color.web("#2980B9")));
        colorBlue.setOpacity(colorBlue.isDisabled() ? 0.3 : 1.0);

        colorOrange.setDisable(usedColors.contains(Color.web("#E67E22")));
        colorOrange.setOpacity(colorOrange.isDisabled() ? 0.3 : 1.0);

        colorGreen.setDisable(usedColors.contains(Color.web("#27AE60")));
        colorGreen.setOpacity(colorGreen.isDisabled() ? 0.3 : 1.0);
    }

    /**
     * Handle pick red.
     */
    @FXML
    private void handlePickRed() {
        pickColor(Color.web("#C0392B"));
    }

    /**
     * Handle pick blue.
     */
    @FXML
    private void handlePickBlue() {
        pickColor(Color.web("#2980B9"));
    }

    /**
     * Handle pick orange.
     */
    @FXML
    private void handlePickOrange() {
        pickColor(Color.web("#E67E22"));
    }

    /**
     * Handle pick green.
     */
    @FXML
    private void handlePickGreen() {
        pickColor(Color.web("#27AE60"));
    }

    /**
     * Pick color.
     *
     * @param color the color
     */
    private void pickColor(Color color) {
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
        if (onColorPicked != null) {
            onColorPicked.accept(color);
        }
    }
}
