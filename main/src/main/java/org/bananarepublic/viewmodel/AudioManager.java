package org.bananarepublic.viewmodel;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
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
    private final Map<String, Media> bgmCache = new HashMap<>();
    private String currentBgmPath;
    private final DoubleBinding bgmVolumeBinding;

    private AudioManager() {
        VolumeSettings settings = VolumeSettings.getInstance();
        
        // Create a reactive binding for BGM volume
        bgmVolumeBinding = Bindings.createDoubleBinding(
            () -> settings.getMasterVolume() * settings.getMusicVolume(),
            settings.masterVolumeProperty(),
            settings.musicVolumeProperty()
        );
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
        Platform.runLater(() -> {
            if (resourcePath.equals(currentBgmPath) && bgmPlayer != null) {
                if (bgmPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                    return;
                }
                bgmPlayer.play();
                return;
            }
            currentBgmPath = resourcePath;

            if (bgmPlayer != null) {
                bgmPlayer.stop();
                bgmPlayer.volumeProperty().unbind();
                bgmPlayer.dispose();
            }
            
            try {
                Media media = bgmCache.computeIfAbsent(resourcePath, path -> {
                    URL url = getClass().getResource(path);
                    if (url == null) {
                        System.err.println("BGM file not found: " + path);
                        return null;
                    }
                    return new Media(url.toExternalForm());
                });
                
                if (media != null) {
                    bgmPlayer = new MediaPlayer(media);
                    bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop forever
                    bgmPlayer.volumeProperty().bind(bgmVolumeBinding);
                    bgmPlayer.play();
                }
            } catch (Exception e) {
                System.err.println("Failed to play BGM: " + e.getMessage());
            }
        });
    }

    /**
     * Stops the currently playing background music.
     */
    public void stopBgm() {
        Platform.runLater(() -> {
            if (bgmPlayer != null) {
                bgmPlayer.stop();
            }
            currentBgmPath = null;
        });
    }

    /**
     * Pauses the currently playing background music.
     */
    public void pauseBgm() {
        Platform.runLater(() -> {
            if (bgmPlayer != null && bgmPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                bgmPlayer.pause();
            }
        });
    }

    /**
     * Resumes the paused background music.
     */
    public void resumeBgm() {
        Platform.runLater(() -> {
            if (bgmPlayer != null && bgmPlayer.getStatus() == MediaPlayer.Status.PAUSED) {
                bgmPlayer.play();
            }
        });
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


}
