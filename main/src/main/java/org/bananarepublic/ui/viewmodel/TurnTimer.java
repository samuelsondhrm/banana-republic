package org.bananarepublic.ui.viewmodel;

import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import java.util.Timer;
import java.util.TimerTask;

// utility class to manage the turn countdown timer that runs in a background thread
/**
 * TurnTimer represents the Turn timer class.
 */
public class TurnTimer {
    /**
     * The seconds remaining.
     */
    private final IntegerProperty secondsRemaining = new SimpleIntegerProperty(0);
    /**
     * The timer.
     */
    private Timer timer;
    /**
     * The on time up action.
     */
    private Runnable onTimeUpAction;
    /**
     * The max seconds.
     */
    private final int maxSeconds;

    /**
     * Constructs a new TurnTimer.
     *
     * @param maxSeconds the max seconds
     */
    public TurnTimer(int maxSeconds) {
        this.maxSeconds = maxSeconds;
    }

    /**
     * Sets the action to be executed when the timer reaches 0.
     * 
     * @param onTimeUpAction The action to execute.
     */
    public void setOnTimeUp(Runnable onTimeUpAction) {
        this.onTimeUpAction = onTimeUpAction;
    }

    /**
     * Seconds remaining property.
     *
     * @return the seconds remaining property value
     */
    public IntegerProperty secondsRemainingProperty() {
        return secondsRemaining;
    }

    /**
     * Gets the seconds remaining.
     *
     * @return the get seconds remaining value
     */
    public int getSecondsRemaining() {
        return secondsRemaining.get();
    }

    /**
     * Sets the displayed countdown without starting the timer thread.
     *
     * @param seconds seconds remaining (clamped to 0..{@link #maxSeconds})
     */
    public void setSecondsRemaining(int seconds) {
        int clamped = Math.max(0, Math.min(maxSeconds, seconds));
        Platform.runLater(() -> secondsRemaining.set(clamped));
    }

    /**
     * Starts the timer from the maximum seconds.
     * If a timer is already running, it will be stopped and restarted.
     */
    public void start() {
        stop(); // Ensure any existing timer is stopped

        Platform.runLater(() -> secondsRemaining.set(maxSeconds));

        timer = new Timer("TurnTimer-Thread", true); // Run as daemon thread
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    int current = secondsRemaining.get();
                    if (current > 0) {
                        secondsRemaining.set(current - 1);
                    } else {
                        stop();
                        if (onTimeUpAction != null) {
                            onTimeUpAction.run();
                        }
                    }
                });
            }
        }, 1000, 1000); // delay 1s, period 1s
    }

    /**
     * Stops the timer if it is currently running.
     */
    public void stop() {
        if (timer != null) {
            timer.cancel();
            timer.purge();
            timer = null;
        }
    }
}
