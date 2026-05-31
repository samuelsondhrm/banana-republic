package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

/**
 * Lab (Laboratorium) is a structure that can be built on a vertex
 */
public class Laboratory extends Structure {
    /**
     * Constructor for Laboratorium
     * 
     * @param owner the player who owns the lab
     */
    public Laboratory(Player owner) {
        super(owner);
    }
}