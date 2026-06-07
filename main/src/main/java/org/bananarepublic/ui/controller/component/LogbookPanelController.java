package org.bananarepublic.ui.controller.component;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;

/**
 * LogbookPanelController represents the Logbook panel controller class.
 */
public class LogbookPanelController {

    /**
     * Constructs a new LogbookPanelController.
     */
    public LogbookPanelController() {
    }

    /**
     * The logbook list.
     */
    @FXML
    private ListView<String> logbookList;

    /**
     * Initialize.
     */
    @FXML
    public void initialize() {
        // Initialization logic for LogbookPanel
    }

    /**
     * Gets the logbook list.
     *
     * @return the get logbook list value
     */
    public ListView<String> getLogbookList() {
        return logbookList;
    }
}
