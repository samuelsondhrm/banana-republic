package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

/**
 * Abstract class representing a structure built on a vertex
 * Has owner (Player), location (Vertex), and type (StructureType)
 */
public abstract class Structure {
    /**
     * Player who owns this structure
     */
    protected Player owner = null;

    /**
     * Create a structure with the given owner
     * 
     * @param owner
     */
    Structure(Player owner) {
        this.owner = owner;
    }

    /**
     * Getter for owner
     * 
     * @return owner
     */
    public Player getOwner() {
        return owner;
    }

    /**
     * Setter for owner
     *
     * @param owner
     */
    public void setOwner(Player owner) {
        this.owner = owner;
    }
}