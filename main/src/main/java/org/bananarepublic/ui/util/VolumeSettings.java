package org.bananarepublic.ui.util;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

/**
 * Singleton class to manage the volume settings across the application.
 * Values are stored as doubles between 0.0 and 1.0.
 */
public class VolumeSettings {
    /**
     * The singleton instance.
     */
    private static final VolumeSettings INSTANCE = new VolumeSettings();

    // Default volume is 50%
    /**
     * The master volume.
     */
    private final DoubleProperty masterVolume = new SimpleDoubleProperty(0.5);
    /**
     * The bgm volume.
     */
    private final DoubleProperty bgmVolume = new SimpleDoubleProperty(0.5);
    /**
     * The sfx volume.
     */
    private final DoubleProperty sfxVolume = new SimpleDoubleProperty(0.5);

    /**
     * Constructs a new VolumeSettings.
     */
    private VolumeSettings() {
    }

    /**
     * Gets the instance.
     *
     * @return the get instance value
     */
    public static VolumeSettings getInstance() {
        return INSTANCE;
    }

    /**
     * Master volume property.
     *
     * @return the master volume property value
     */
    public DoubleProperty masterVolumeProperty() {
        return masterVolume;
    }

    /**
     * Gets the master volume.
     *
     * @return the get master volume value
     */
    public double getMasterVolume() {
        return masterVolume.get();
    }

    /**
     * Sets the master volume.
     *
     * @param volume the volume
     */
    public void setMasterVolume(double volume) {
        masterVolume.set(volume);
    }

    /**
     * Bgm volume property.
     *
     * @return the bgm volume property value
     */
    public DoubleProperty bgmVolumeProperty() {
        return bgmVolume;
    }

    /**
     * Gets the bgm volume.
     *
     * @return the get bgm volume value
     */
    public double getBgmVolume() {
        return bgmVolume.get();
    }

    /**
     * Sets the bgm volume.
     *
     * @param volume the volume
     */
    public void setBgmVolume(double volume) {
        bgmVolume.set(volume);
    }

    /**
     * Sfx volume property.
     *
     * @return the sfx volume property value
     */
    public DoubleProperty sfxVolumeProperty() {
        return sfxVolume;
    }

    /**
     * Gets the sfx volume.
     *
     * @return the get sfx volume value
     */
    public double getSfxVolume() {
        return sfxVolume.get();
    }

    /**
     * Sets the sfx volume.
     *
     * @param volume the volume
     */
    public void setSfxVolume(double volume) {
        sfxVolume.set(volume);
    }
}
