package org.bananarepublic.plugin.bot;

import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.PlayerStrategy;
import org.bananarepublic.api.model.Response;

public class ExampleBot implements PlayerStrategy {

    @Override
    public Response<Void> takeTurn(GameState state) {
        throw new UnsupportedOperationException("Unimplemented method 'takeTurn'");
    }
}
