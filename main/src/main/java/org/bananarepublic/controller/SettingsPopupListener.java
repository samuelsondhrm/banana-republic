package org.bananarepublic.controller;

import java.io.File;

/**
 * Listener interface for SettingsPopup interactions.
 * This decouples the UI Controller from the backend logic.
 */
public interface SettingsPopupListener {

    /**
     * Called when a save game slot is selected.
     * 
     * @param slotIndex the index of the selected save slot (e.g., 0 to 4)
     */
    void onSaveRequested(int slotIndex);

    /**
     * Called when the user wants to apply a loaded plugin.
     * 
     * @param file the .jar file selected by the user
     */
    void onPluginLoadRequested(File file);

    /**
     * Called when the user clicks 'APPLY CHANGES' in the Volume tab.
     * 
     * @param master master volume level (0.0 to 100.0)
     * @param music  music volume level (0.0 to 100.0)
     * @param sfx    sfx volume level (0.0 to 100.0)
     */
    void onVolumeApplyRequested(double master, double music, double sfx);
}
