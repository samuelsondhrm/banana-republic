package org.bananarepublic.controller.components;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class LogbookPanelController {
    
    @FXML
    private ListView<String> logbookList;

    @FXML
    public void initialize() {
        // Initialization logic for LogbookPanel
    }

    public ListView<String> getLogbookList() {
        return logbookList;
    }
}
