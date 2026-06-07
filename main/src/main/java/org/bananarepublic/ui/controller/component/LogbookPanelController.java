package org.bananarepublic.ui.controller.component;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;

/**
 * Controller for the logbook list embedded in the game screen.
 */
public class LogbookPanelController {

    /**
     * Constructs a new LogbookPanelController.
     */
    public LogbookPanelController() {
    }

    /**
     * List view populated with logbook entries.
     */
    @FXML
    private ListView<String> logbookList;

    /**
     * Returns the injected logbook list so the game controller can bind it to the
     * logbook view model.
     *
     * @return the logbook list view
     */
    public ListView<String> getLogbookList() {
        return logbookList;
    }
}
