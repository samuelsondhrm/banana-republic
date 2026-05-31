package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;

import java.util.Map;

/**
 * Abstract class representing a structure built on a vertex
 * Has owner (Player), location (Vertex), and type (StructureType)
 */
public abstract class Structure implements Building {
    /**
     * Player who owns this structure
     */
    private Player owner = null;

    /**
     * Vertex location where this structure is placed
     */
    private Vertex location;

    /**
     * Type of this structure
     */
    private StructureType type;

    /**
     * Gives resources of type to the owner
     * 
     * @param terrain enum
     */
    public void giveResources(TerrainType terrain) {
        if (terrain == TerrainType.GURUN)
            return;

        ResourceType resource = terrain.toResource();
        getOwner().addResource(resource, getType().getResourceCount());
    }

    /**
     * Sets the owner of a structure
     * 
     * @param p player
     */
    public void setOwner(Player p) {
        if (this.owner == null)
            this.owner = p;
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
     * Getter for location
     * 
     * @return location
     */
    public Vertex getLocation() {
        return location;
    }

    /**
     * Setter for location
     * 
     * @param location coord
     */
    public void setLocation(Vertex location) {
        this.location = location;
    }

    /**
     * Getter for type
     * 
     * @return type of enum StructureType
     */
    public StructureType getType() {
        return type;
    }

    /**
     * Setter for type
     * 
     * @param t type of enum StructureType
     */
    public void setType(StructureType t) {
        this.type = t;
    }

    public abstract Map<Integer, Map<ResourceType, Integer>> collectResource(ResourceType type);
}