package org.bananarepublic.viewmodel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Observable logbook for game event messages.
 * Entries are added by GameViewModel when events occur.
 * Bound to ListView in GameView via logbookListView.setItems().
 */
public class LogbookViewModel {

    private final ObservableList<String> entries = FXCollections.observableArrayList();

    /**
     * Adds a log entry. Called from GameViewModel after actions.
     * Must be called on JavaFX Application Thread.
     */
    public void addEntry(String message) {
        entries.add(0, message); // newest first
    }

    public ObservableList<String> getEntries() {
        return entries;
    }

    public void clear() {
        entries.clear();
    }
}
