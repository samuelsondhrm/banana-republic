package org.bananarepublic.plugin.bot;

import org.bananarepublic.api.plugin.bot.BotGameView;
import org.bananarepublic.api.plugin.bot.BotTurnPlan;
import org.bananarepublic.api.plugin.bot.command.EndTurnCommand;
import org.bananarepublic.api.plugin.bot.PlayerStrategy;
import org.bananarepublic.api.plugin.bot.command.RollDiceCommand;

/**
 * ExampleBot represents the Example bot class.
 */
public class ExampleBot implements PlayerStrategy {
    /**
     * Constructs a new ExampleBot.
     */
    public ExampleBot() {
    }

    /**
     * Choose turn.
     *
     * @param view the view
     * @return the choose turn value
     */
    @Override
    public BotTurnPlan chooseTurn(BotGameView view) {
        return BotTurnPlan.of(new RollDiceCommand(), new EndTurnCommand());
    }
}
