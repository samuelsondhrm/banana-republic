package org.bananarepublic.controller;

import org.bananarepublic.viewmodel.GameViewModel;
import org.bananarepublic.api.model.PlayerStrategy;

/**
 * Application-level singleton holding the current GameViewModel.
 * Renamed from GameContext to avoid collision with core.game.GameContext.
 */
public class AppSession {
    private static final AppSession instance = new AppSession();
    private GameViewModel gameViewModel;

    private AppSession() {
    }

    public static AppSession getInstance() {
        return instance;
    }

    public GameViewModel getGameViewModel() {
        return gameViewModel;
    }

    public void setGameViewModel(GameViewModel gameViewModel) {
        this.gameViewModel = gameViewModel;
    }

    private PlayerStrategy loadedBotStrategy;

    public void setLoadedBotStrategy(PlayerStrategy strategy) {
        this.loadedBotStrategy = strategy;
    }

    public PlayerStrategy getLoadedBotStrategy() {
        return loadedBotStrategy;
    }
}
