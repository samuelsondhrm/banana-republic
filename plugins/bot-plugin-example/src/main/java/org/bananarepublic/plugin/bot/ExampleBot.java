package org.bananarepublic.plugin.bot;

import org.bananarepublic.api.PlayerStrategy;
import org.bananarepublic.api.model.Action;
import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.Player;

public class ExampleBot implements PlayerStrategy {

    @Override
    public Action takeTurn(GameState state) {
        return Action.PASS;
    }
}
