package org.bananarepublic.controller;

import org.bananarepublic.viewmodel.GameViewModel;

public class GameContext {
    private static GameContext instance;
    private GameViewModel gameViewModel;

    private GameContext() {}

    public static GameContext getInstance() {
        if (instance == null) {
            instance = new GameContext();
        }
        return instance;
    }

    public GameViewModel getGameViewModel() {
        return gameViewModel;
    }

    public void setGameViewModel(GameViewModel gameViewModel) {
        this.gameViewModel = gameViewModel;
    }
}
