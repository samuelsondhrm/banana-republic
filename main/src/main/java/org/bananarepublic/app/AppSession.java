package org.bananarepublic.app;

import org.bananarepublic.ui.viewmodel.GameViewModel;
import org.bananarepublic.api.plugin.bot.PlayerStrategy;

/**
 * Application-level singleton holding the current GameViewModel.
 * Application-level session holder for the active game view model.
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
