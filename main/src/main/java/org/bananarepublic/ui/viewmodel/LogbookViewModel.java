package org.bananarepublic.ui.viewmodel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Observable logbook for game event messages.
 * Entries are added by GameViewModel when events occur.
 * Bound to ListView in GameView via logbookListView.setItems().
 */
public class LogbookViewModel {

    /**
     * Constructs a new LogbookViewModel.
     */
    public LogbookViewModel() {
    }

    /**
     * The entries.
     */
    private final ObservableList<String> entries = FXCollections.observableArrayList();

    /**
     * Adds a log entry. Called from GameViewModel after actions.
     * Must be called on JavaFX Application Thread.
     *
     * @param message the log message to add
     */
    public void addEntry(String message) {
        entries.add(0, message);
    }

    /**
     * Gets the entries.
     *
     * @return the get entries value
     */
    public ObservableList<String> getEntries() {
        return entries;
    }

    /**
     * Clear.
     */
    public void clear() {
        entries.clear();
    }
}
