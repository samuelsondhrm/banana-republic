package org.bananarepublic.core.game;

/**
 * Observer interface for game events.
 * Implemented by GameViewModel, called by Mediator after each Action completes.
 *
 * Uses flat signature as proposed by Core team — GameViewModel decides
 * what to update based on actionId.
 */
public interface GameEventListener {
    /**
     * Called after any Action is executed.
     *
     * @param actionId   Action type identifier (e.g. "buildPost", "rollDice", "buildRoad", "buildLab")
     * @param playerID   ID of the player who performed the action
     * @param success    Whether the action succeeded
     * @param message    Human-readable message describing the result
     */
    void onNotify(String actionId, int playerID, boolean success, String message);
}
