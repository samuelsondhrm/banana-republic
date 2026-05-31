package org.bananarepublic.core.action;

import org.bananarepublic.core.game.Mediator;

import java.util.HashMap;
import java.util.Map;

public class StartGame implements Action {
    private Mediator mediator;
    public static final String ID = "startGame";

    public StartGame(Mediator m) {
        this.mediator = m;

        if (mediator.getGameStatus() != Mediator.GameStatus.WAITING) {
            throw new IllegalStateException("Game is already running");
        }
    }

    @Override
    public Map<Integer, ActionResponse> execute() {
        Map<Integer, ActionResponse> toReturn = new HashMap<>();

        for (int id : mediator.getTurnOrder()) {
            toReturn.put(id, new ActionResponse(true, "Game started!", null));
        }

        mediator.setGameStatus(Mediator.GameStatus.SETUP);
        org.bananarepublic.core.event.GameEventPublisher.getInstance()
                .publishGameStatusChanged(Mediator.GameStatus.SETUP);
        org.bananarepublic.core.event.GameEventPublisher.getInstance().publishActionExecuted(this, toReturn);
        return toReturn;
    }

}
