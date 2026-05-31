package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

public abstract class Building extends Structure {
    /**
     * Create a building with the given owner
     *
     * @param owner
     */
    Building(Player owner) {
        super(owner);
    }

}
