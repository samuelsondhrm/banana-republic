package org.bananarepublic.ui.util;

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
 * Singleton class to handle playing BGM (Background Music) and SFX (Sound
 * Effects).
 * It listens to VolumeSettings to adjust the playback volumes automatically.
 */
public class AudioManager {
    /**
     * The singleton instance.
     */
    private static final AudioManager INSTANCE = new AudioManager();

    /**
     * The bgm player.
     */
    private MediaPlayer bgmPlayer;
    /**
     * The sfx cache.
     */
    private final Map<String, AudioClip> sfxCache = new HashMap<>();
    /**
     * The bgm cache.
     */
    private final Map<String, Media> bgmCache = new HashMap<>();
    /**
     * The current bgm path.
     */
    private String currentBgmPath;
    /**
     * The bgm volume binding.
     */
    private final DoubleBinding bgmVolumeBinding;

    /**
     * Constructs a new AudioManager.
     */
    private AudioManager() {
        VolumeSettings settings = VolumeSettings.getInstance();

        // Create a reactive binding for BGM volume
        bgmVolumeBinding = Bindings.createDoubleBinding(
                () -> settings.getMasterVolume() * settings.getMusicVolume(),
                settings.masterVolumeProperty(),
                settings.musicVolumeProperty());
    }

    /**
     * Gets the instance.
     *
     * @return the get instance value
     */
    public static AudioManager getInstance() {
        return INSTANCE;
    }

    /**
     * Plays background music from the given resource path.
     * The music will loop indefinitely.
     * 
     * @param resourcePath path to the audio file (e.g. "/audio/bgm.mp3")
     */
    public void playBgm(String resourcePath) {
        System.out.println("[AudioManager] Request to play BGM: " + resourcePath);
        Platform.runLater(() -> {
            if (resourcePath.equals(currentBgmPath) && bgmPlayer != null) {
                System.out.println("[AudioManager] BGM path matches current. Status: " + bgmPlayer.getStatus());
                if (bgmPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                    return;
                }
                bgmPlayer.play();
                return;
            }
            currentBgmPath = resourcePath;

            if (bgmPlayer != null) {
                System.out.println("[AudioManager] Stopping and disposing old BGM player");
                bgmPlayer.stop();
                bgmPlayer.volumeProperty().unbind();
                bgmPlayer.dispose();
                bgmPlayer = null;
            }

            try {
                URL url = getClass().getResource(resourcePath);
                System.out.println("[AudioManager] Resource URL: " + url);
                if (url == null) {
                    System.err.println("[AudioManager] BGM file not found on classpath: " + resourcePath);
                    return;
                }

                Media media = bgmCache.computeIfAbsent(resourcePath, path -> new Media(url.toExternalForm()));

                bgmPlayer = new MediaPlayer(media);
                bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop forever
                bgmPlayer.volumeProperty().bind(bgmVolumeBinding);

                bgmPlayer.setOnError(() -> {
                    System.err.println("[AudioManager] MediaPlayer error: " + bgmPlayer.getError());
                    if (bgmPlayer.getError() != null) {
                        bgmPlayer.getError().printStackTrace();
                    }

                    // Fallback to /audio/bgm.mp3 if /audio/menu-bgm.mp3 or /audio/endgame-bgm.mp3
                    // fails to play
                    if ("/audio/menu-bgm.mp3".equals(resourcePath) || "/audio/endgame-bgm.mp3".equals(resourcePath)) {
                        System.out.println(
                                "[AudioManager] Failed to play " + resourcePath + ". Falling back to /audio/bgm.mp3");
                        Platform.runLater(() -> playBgm("/audio/bgm.mp3"));
                    }
                });

                bgmPlayer.setOnPlaying(() -> {
                    System.out.println("[AudioManager] BGM playback started successfully: " + resourcePath);
                });

                bgmPlayer.setOnReady(() -> {
                    System.out.println("[AudioManager] MediaPlayer is ready for: " + resourcePath);
                });

                System.out.println("[AudioManager] Calling play() on MediaPlayer");
                bgmPlayer.play();
            } catch (Exception e) {
                System.err.println("[AudioManager] Failed to play BGM: " + e.getMessage());
                e.printStackTrace();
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
     * 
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
