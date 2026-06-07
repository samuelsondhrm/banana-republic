package org.bananarepublic.ui.controller.screen;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;

/**
 * Controller for the pre-game StartMenuView container.
 * Lays the foundation for dynamic content routing. Latar belakang dikelola
 * sepenuhnya secara terpusat oleh JavaFX CSS Engine.
 */
public class StartMenuController {
    /**
     * Constructs a new StartMenuController.
     */
    public StartMenuController() {
    }

    /**
     * The background pane.
     */
    @FXML
    private Pane backgroundPane;

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        // Background loading is fully managed by CSS for robust multi-module compile
        // assets
    }
}
