package org.bananarepublic.plugin.bot;

import org.bananarepublic.api.model.BotGameView;
import org.bananarepublic.api.model.BotTurnPlan;
import org.bananarepublic.api.model.EndTurnCommand;
import org.bananarepublic.api.model.PlayerStrategy;
import org.bananarepublic.api.model.RollDiceCommand;

public class ExampleBot implements PlayerStrategy {
    @Override
    public BotTurnPlan chooseTurn(BotGameView view) {
        return BotTurnPlan.of(new RollDiceCommand(), new EndTurnCommand());
    }
}
