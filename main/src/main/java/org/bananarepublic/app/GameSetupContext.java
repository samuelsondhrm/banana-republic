package org.bananarepublic.app;

/**
 * GameSetupContext represents the Game setup context class.
 */
public class GameSetupContext {
    /**
     * The singleton instance.
     */
    private static final GameSetupContext INSTANCE = new GameSetupContext();
    /**
     * The player count.
     */
    private int playerCount = 0;

    /**
     * Constructs a new GameSetupContext.
     */
    private GameSetupContext() {
    }

    /**
     * Gets the instance.
     *
     * @return the get instance value
     */
    public static GameSetupContext getInstance() {
        return INSTANCE;
    }

    /**
     * Gets the player count.
     *
     * @return the get player count value
     */
    public int getPlayerCount() {
        return playerCount;
    }

    /**
     * Sets the player count.
     *
     * @param playerCount the player count
     */
    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }
}
