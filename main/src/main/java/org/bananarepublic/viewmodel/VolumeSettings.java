package org.bananarepublic.viewmodel;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/**
 * Singleton class to manage the volume settings across the application.
 * Values are stored as doubles between 0.0 and 1.0.
 */
public class VolumeSettings {
    private static VolumeSettings instance;

    // Default volume is 50%
    private final DoubleProperty masterVolume = new SimpleDoubleProperty(0.5);
    private final DoubleProperty musicVolume = new SimpleDoubleProperty(0.5);
    private final DoubleProperty sfxVolume = new SimpleDoubleProperty(0.5);

    private VolumeSettings() {}

    public static VolumeSettings getInstance() {
        if (instance == null) {
            instance = new VolumeSettings();
        }
        return instance;
    }

    public DoubleProperty masterVolumeProperty() {
        return masterVolume;
    }

    public double getMasterVolume() {
        return masterVolume.get();
    }

    public void setMasterVolume(double volume) {
        masterVolume.set(volume);
    }

    public DoubleProperty musicVolumeProperty() {
        return musicVolume;
    }

    public double getMusicVolume() {
        return musicVolume.get();
    }

    public void setMusicVolume(double volume) {
        musicVolume.set(volume);
    }

    public DoubleProperty sfxVolumeProperty() {
        return sfxVolume;
    }

    public double getSfxVolume() {
        return sfxVolume.get();
    }

    public void setSfxVolume(double volume) {
        sfxVolume.set(volume);
    }
}
