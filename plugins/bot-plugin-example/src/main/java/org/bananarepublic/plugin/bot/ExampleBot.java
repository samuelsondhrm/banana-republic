package org.bananarepublic.plugin.bot;

import org.bananarepublic.api.plugin.bot.BotGameView;
import org.bananarepublic.api.plugin.bot.BotTurnPlan;
import org.bananarepublic.api.plugin.bot.command.EndTurnCommand;
import org.bananarepublic.api.plugin.bot.PlayerStrategy;
import org.bananarepublic.api.plugin.bot.command.RollDiceCommand;

public class ExampleBot implements PlayerStrategy {
    @Override
    public BotTurnPlan chooseTurn(BotGameView view) {
        return BotTurnPlan.of(new RollDiceCommand(), new EndTurnCommand());
    }
}
