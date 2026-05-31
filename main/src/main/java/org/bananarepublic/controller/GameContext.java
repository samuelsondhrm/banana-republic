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
}
