package org.bananarepublic.app;

import org.bananarepublic.ui.viewmodel.GameViewModel;
import org.bananarepublic.api.plugin.bot.PlayerStrategy;

/**
 * Application-level singleton holding the current GameViewModel.
 * Application-level session holder for the active game view model.
 */
public class AppSession {
    /**
     * The singleton instance.
     */
    private static final AppSession instance = new AppSession();
    /**
     * The game view model.
     */
    private GameViewModel gameViewModel;

    /**
     * Constructs a new AppSession.
     */
    private AppSession() {
    }

    /**
     * Gets the instance.
     *
     * @return the get instance value
     */
    public static AppSession getInstance() {
        return instance;
    }

    /**
     * Gets the game view model.
     *
     * @return the get game view model value
     */
    public GameViewModel getGameViewModel() {
        return gameViewModel;
    }

    /**
     * Sets the game view model.
     *
     * @param gameViewModel the game view model
     */
    public void setGameViewModel(GameViewModel gameViewModel) {
        this.gameViewModel = gameViewModel;
    }

    /**
     * The loaded bot strategy.
     */
    private PlayerStrategy loadedBotStrategy;

    /**
     * Sets the loaded bot strategy.
     *
     * @param strategy the strategy
     */
    public void setLoadedBotStrategy(PlayerStrategy strategy) {
        this.loadedBotStrategy = strategy;
    }

    /**
     * Gets the loaded bot strategy.
     *
     * @return the get loaded bot strategy value
     */
    public PlayerStrategy getLoadedBotStrategy() {
        return loadedBotStrategy;
    }
}
