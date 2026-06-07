package org.bananarepublic.ui.controller.screen;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.bananarepublic.ui.navigation.SceneRouter;

/**
 * Controller for the SplashLoading screen.
 * Handles progress bar animation and safe delay for OS Audio / JavaFX
 * handshakes.
 */
public class SplashLoadingController {
    /**
     * Constructs a new SplashLoadingController.
     */
    public SplashLoadingController() {
    }

    /**
     * The root pane.
     */
    @FXML
    private VBox rootPane;

    /**
     * The progress bar.
     */
    @FXML
    private ProgressBar progressBar;

    /**
     * The status label.
     */
    @FXML
    private Label statusLabel;

    /**
     * Initialize.
     */
    public void initialize() {
        // Progress bar loading animation
        javafx.animation.Timeline progressTimeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(Duration.ZERO,
                        new javafx.animation.KeyValue(progressBar.progressProperty(), 0)),
                new javafx.animation.KeyFrame(Duration.millis(1500),
                        new javafx.animation.KeyValue(progressBar.progressProperty(), 1.0)));

        // Update dots for "LOADING..." dynamically to match the mockup
        PauseTransition dot1 = new PauseTransition(Duration.millis(400));
        dot1.setOnFinished(e -> statusLabel.setText("LOADING."));

        PauseTransition dot2 = new PauseTransition(Duration.millis(800));
        dot2.setOnFinished(e -> statusLabel.setText("LOADING.."));

        PauseTransition dot3 = new PauseTransition(Duration.millis(1200));
        dot3.setOnFinished(e -> statusLabel.setText("LOADING..."));

        progressTimeline.play();
        dot1.play();
        dot2.play();
        dot3.play();

        // Safe delay for OS Audio and JavaFX Toolkit handshakes (1.8s)
        PauseTransition transitionDelay = new PauseTransition(Duration.millis(1800));
        transitionDelay.setOnFinished(event -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), rootPane);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(fadeEvent -> {
                SceneRouter.getInstance().navigateTo(SceneRouter.Screen.MAIN_MENU);
            });
            fadeOut.play();
        });
        transitionDelay.play();
    }
}
