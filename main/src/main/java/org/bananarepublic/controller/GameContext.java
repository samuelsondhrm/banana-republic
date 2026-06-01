package org.bananarepublic.controller;

import org.bananarepublic.viewmodel.GameViewModel;

public class GameContext {
    private static final GameContext instance = new GameContext();
    private GameViewModel gameViewModel;

    private GameContext() {}

    public static GameContext getInstance() {
        return instance;
    }

    public GameViewModel getGameViewModel() {
        return gameViewModel;
    }

    public void setGameViewModel(GameViewModel gameViewModel) {
        this.gameViewModel = gameViewModel;
    }

    private org.bananarepublic.api.PlayerStrategy loadedBotStrategy;

    public void setLoadedBotStrategy(org.bananarepublic.api.PlayerStrategy strategy) {
        this.loadedBotStrategy = strategy;
    }

    public org.bananarepublic.api.PlayerStrategy getLoadedBotStrategy() {
        return loadedBotStrategy;
    }
}
