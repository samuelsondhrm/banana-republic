package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

/**
 * Represents a road built by a player on an edge
 */
public class Road {
    /**
     * Player who owns this road
     */
    private Player owner = null;

    /**
     * Edge location where this road is placed
     */
    private Edge edge;

    /**
     * Whether this road has been visited (for longest path calculation)
     */
    private boolean visited = false;

    /**
     * Places the road on an edge for a player
     * 
     * @param e edge to place the road on
     * @param p player who owns the road
     */
    public void place(Edge e, Player p) {
        this.edge = e;
        this.owner = p;
        e.setRoad(this);
    }

    /**
     * Getter for owner of the road
     * 
     * @return player who owns the road
     */
    public Player getOwner() {
        return this.owner;
    }

    /**
     * Getter for location
     * 
     * @return EdgeLocation
     */
    public Edge getLocation() {
        return edge;
    }

    /**
     * Getter
     * 
     * @return visited
     */
    public boolean isVisited() {
        return visited;
    }

    /**
     * Setter for visited to true
     */
    public void visit() {
        visited = true;
    }

    /**
     * Setter for visited to false
     */
    public void resetVisited() {
        visited = false;
    }
}