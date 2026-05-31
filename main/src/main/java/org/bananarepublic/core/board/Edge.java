package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

/**
 * Edge represents a connection between two vertices on the board where roads
 * can be built.
 */
public class Edge {
    /**
     * Edge canonical position on the board
     */
    private final EdgePos position;

    /**
     * Player who owns the road on this edge, null if no road
     */
    private Player roadOwner = null;

    /**
     * Constructs an edge with the given position
     * 
     * @param pos canonical position of the edge on the board
     */
    public Edge(EdgePos pos) {
        this.position = pos;
    }

    /**
     * Checks if edge has a road
     * 
     * @return true if a road is built
     */
    public boolean hasRoad() {
        return roadOwner != null;
    }

    /**
     * Sets the road owner for this edge
     * 
     * @param p player who owns the road
     */
    public void setRoad(Player p) {
        this.roadOwner = p;
    }

    /**
     * Get the player who owns the road on this edge
     * 
     * @return player object who owns the road, null if no road
     */
    public Player getRoadOwner() {
        return roadOwner;
    }

    /**
     * Get the canonical position of this edge
     * 
     * @return EdgePos of this edge
     */
    public EdgePos position() {
        return this.position;
    }
}