package org.bananarepublic.controller;

public class GameSetupContext {
    private static GameSetupContext instance;
    private int playerCount = 0;

    private GameSetupContext() {}

    public static GameSetupContext getInstance() {
        if (instance == null) {
            instance = new GameSetupContext();
        }
        return instance;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }
}
