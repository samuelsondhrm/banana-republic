package org.bananarepublic.api.plugin.bot;

/**
 * PlayerStrategy represents the Player strategy interface.
 */
public interface PlayerStrategy {
    /**
     * Choose turn.
     *
     * @param view the view
     * @return the choose turn value
     */
    BotTurnPlan chooseTurn(BotGameView view);
}
