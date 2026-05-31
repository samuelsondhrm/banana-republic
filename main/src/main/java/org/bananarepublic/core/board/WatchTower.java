package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

/**
 * Pos Pantau is a structure that can be built on a vertex
 */
public class WatchTower extends Structure {

    /**
     * Constructor for WatchTower (Pos Pantau)
     * 
     * @param owner the player who owns the watchtower
     */
    public WatchTower(Player owner) {
        super(owner);
    }
}