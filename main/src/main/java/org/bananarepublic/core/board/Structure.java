package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;


/**
 * Player p
 * VertextLocation for coordiante
 * StructureType enum
 */
public abstract class Structure{
    private Player owner = null;
    private VertexLocation location;
    private StructureType type;

    /**
     * gives resources of type to the owner
     * @param type of enum StructureType
     */
    public abstract void giveResources(StructureType type);

    /**
     * sets the owner of a structure
     * @param p player
     */
    public void setOwner(Player p){
        if (this.owner == null)
            this.owner = p;
    }

    /**
     * Getter for owner
     * @return owner
     */
    public Player getOwner(){
        return owner;
    }

    /**
     * Getter for location
     * @return location
     */
    public VertexLocation getLocation() {
        return location;
    }
    /**
     * Setter for location
     * @param location coord
     */
    public void setLocation(VertexLocation location) {
        this.location = location;
    }

    /**
     * Getter for type
     * @return type of enum StructureType
     */
    public StructureType getType() {
        return type;
    }

    /**
     * Setter for type
     * @param t type of enum StructureType
     */
    public void setType(StructureType t){
        this.type = t;
    }
}


