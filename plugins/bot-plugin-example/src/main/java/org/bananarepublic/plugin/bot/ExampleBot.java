package org.bananarepublic.plugin.bot;

import org.bananarepublic.api.model.DiceResult;
import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.PlayerStrategy;
import org.bananarepublic.api.model.Response;

public class ExampleBot implements PlayerStrategy {
    // private final GameState state;
    @Override
    public Response<Void> takeTurn(GameState state) {
        state.rollDice();

        state.endTurn();
        return Response.ok("Turn ended. bot has rolled a dice");
    }
}
