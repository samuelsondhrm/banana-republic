package org.bananarepublic.api.plugin.bot;

public interface PlayerStrategy {
    BotTurnPlan chooseTurn(BotGameView view);
}
