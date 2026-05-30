package org.bananarepublic.viewmodel;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Singleton class to handle playing BGM (Background Music) and SFX (Sound Effects).
 * It listens to VolumeSettings to adjust the playback volumes automatically.
 */
public class AudioManager {
    private static AudioManager instance;
    
    private MediaPlayer bgmPlayer;
    private final Map<String, AudioClip> sfxCache = new HashMap<>();

    private AudioManager() {
        VolumeSettings settings = VolumeSettings.getInstance();
        
        // Listen to volume changes to update bgm in real-time
        settings.masterVolumeProperty().addListener((obs, oldV, newV) -> updateBgmVolume());
        settings.musicVolumeProperty().addListener((obs, oldV, newV) -> updateBgmVolume());
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    /**
     * Plays background music from the given resource path.
     * The music will loop indefinitely.
     * @param resourcePath path to the audio file (e.g. "/audio/bgm.mp3")
     */
    public void playBgm(String resourcePath) {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
            bgmPlayer.dispose();
        }
        
        try {
            URL url = getClass().getResource(resourcePath);
            if (url == null) {
                System.err.println("BGM file not found: " + resourcePath);
                return;
            }
            Media media = new Media(url.toExternalForm());
            bgmPlayer = new MediaPlayer(media);
            bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop forever
            updateBgmVolume();
            bgmPlayer.play();
        } catch (Exception e) {
            System.err.println("Failed to play BGM: " + e.getMessage());
        }
    }

    /**
     * Stops the currently playing background music.
     */
    public void stopBgm() {
        if (bgmPlayer != null) {
            bgmPlayer.stop();
        }
    }

    /**
     * Plays a sound effect once from the given resource path.
     * Files are cached after the first load for faster playback.
     * @param resourcePath path to the audio file (e.g. "/audio/click.wav")
     */
    public void playSfx(String resourcePath) {
        try {
            AudioClip clip = sfxCache.computeIfAbsent(resourcePath, path -> {
                URL url = getClass().getResource(path);
                if (url == null) {
                    System.err.println("SFX file not found: " + path);
                    return null;
                }
                return new AudioClip(url.toExternalForm());
            });
            
            if (clip != null) {
                VolumeSettings settings = VolumeSettings.getInstance();
                double effectiveVolume = settings.getMasterVolume() * settings.getSfxVolume();
                clip.play(effectiveVolume);
            }
        } catch (Exception e) {
            System.err.println("Failed to play SFX: " + e.getMessage());
        }
    }

    private void updateBgmVolume() {
        if (bgmPlayer != null) {
            VolumeSettings settings = VolumeSettings.getInstance();
            double effectiveVolume = settings.getMasterVolume() * settings.getMusicVolume();
            bgmPlayer.setVolume(effectiveVolume);
        }
    }
}
