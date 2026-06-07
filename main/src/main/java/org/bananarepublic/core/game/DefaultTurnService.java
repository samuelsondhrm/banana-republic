package org.bananarepublic.core.game;

import org.bananarepublic.api.game.Achievement;

public class DefaultTurnService extends ConcreteTurn {
    public DefaultTurnService(GameData data, Achievement achievement) {
        super(data, achievement);
    }
}
