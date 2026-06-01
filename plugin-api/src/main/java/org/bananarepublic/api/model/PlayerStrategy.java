package org.bananarepublic.api.model;

public interface PlayerStrategy {
    Response<Void> takeTurn(GameState state);
}
