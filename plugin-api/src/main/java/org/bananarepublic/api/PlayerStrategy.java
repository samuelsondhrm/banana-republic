package org.bananarepublic.api;

import org.bananarepublic.api.model.Action;
import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.Player;

public interface PlayerStrategy {
    Action takeTurn(GameState state);
}
