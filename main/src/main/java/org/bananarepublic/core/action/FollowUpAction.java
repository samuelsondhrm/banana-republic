package org.bananarepublic.core.action;

import org.bananarepublic.core.game.Mediator;

public interface FollowUpAction {
    String getID();

    int getPlayerID();

    void setupAction(Mediator mediator, int playerID);

    String getMessage();
}
