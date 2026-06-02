package org.bananarepublic.controller;

public class GameSetupContext {
    private static final GameSetupContext INSTANCE = new GameSetupContext();
    private int playerCount = 0;

    private GameSetupContext() {
    }

    public static GameSetupContext getInstance() {
        return INSTANCE;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }
}
