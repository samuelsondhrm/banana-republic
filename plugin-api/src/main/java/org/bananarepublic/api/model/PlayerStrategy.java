package org.bananarepublic.api.model;

public interface PlayerStrategy {
    BotTurnPlan chooseTurn(BotGameView view);
}
