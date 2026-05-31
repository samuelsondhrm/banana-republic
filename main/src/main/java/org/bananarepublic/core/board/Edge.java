package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Edge represents a connection between two vertices on the board where roads
 * can be built
 */
public class Edge {
    /**
     * Orientation of an edge relative to its tile
     */
    public enum Orientation {
        TOP_LEFT, TOP_RIGHT, RIGHT
    }

    /**
     * List of vertices connected by this edge
     */
    final private List<Vertex> adjacentVertices;

    /**
     * List of edges adjacent to this edge
     */
    final private List<Edge> adjacentEdges;

    /**
     * Unique identifier for the edge
     */
    private final String id;

    /**
     * Road built on this edge, null if empty
     */
    private Road road = null;

    /**
     * Whether this edge is on the coast
     */
    private boolean isCoastal = false;

    /**
     * Orientation of the edge
     */
    @SuppressWarnings("unused")
    private Orientation orientation;

    /**
     * First endpoint vertex of the edge
     */
    Vertex v0 = null;

    /**
     * Second endpoint vertex of the edge
     */
    Vertex v1 = null;

    /**
     * Constructor for Edge
     * 
     * @param id unique identifier
     * @param o  orientation of edge
     */
    public Edge(String id, Orientation o) {
        this.adjacentVertices = new ArrayList<>();
        this.adjacentEdges = new ArrayList<>();
        this.id = id;
        this.orientation = o;
    }

    /**
     * Checks if edge has no road
     * 
     * @return true if no road is built
     */
    public boolean isEmpty() {
        return road == null;
    }

    /**
     * Sets the road on this edge
     * 
     * @param r road to place
     */
    public void setRoad(Road r) {
        this.road = r;
    }

    /**
     * Checks if the road on this edge is owned by a player
     * 
     * @param p player to check ownership
     * @return true if owned by the player
     */
    public boolean isOwnedBy(Player p) {
        return !isEmpty() && road.getOwner() == p;
    }

    /**
     * Adds an adjacent vertex to this edge
     * 
     * @param v vertex to add
     */
    public void addAdjacentVertex(Vertex v) {
        if (!adjacentVertices.contains(v))
            adjacentVertices.add(v);
    }

    /**
     * Adds an adjacent edge to this edge
     * 
     * @param e edge to add
     */
    public void addAdjacentEdge(Edge e) {
        if (e != this && !adjacentEdges.contains(e))
            adjacentEdges.add(e);
    }

    /**
     * Returns the other endpoint of the edge given one endpoint
     * 
     * @param from known endpoint vertex
     * @return the other endpoint vertex
     */
    public Vertex other(Vertex from) {
        if (from == v0)
            return v1;
        if (from == v1)
            return v0;
        throw new IllegalArgumentException("Vertex not an endpoint of this edge");
    }

    /**
     * Returns both endpoint vertices of the edge
     * 
     * @return array of two endpoint vertices
     */
    public Vertex[] endpoints() {
        return new Vertex[] { v0, v1 };
    }

    /**
     * Getter for road on this edge
     * 
     * @return road placed on this edge
     */
    public Road getRoad() {
        return road;
    }

    /**
     * Checks if this edge is coastal
     * 
     * @return true if coastal
     */
    public boolean isCoastal() {
        return isCoastal;
    }

    /**
     * Sets whether this edge is coastal
     * 
     * @param c coastal flag
     */
    public void setCoastal(boolean c) {
        this.isCoastal = c;
    }

    /**
     * Getter for edge id
     * 
     * @return unique identifier string
     */
    public String getId() {
        return this.id;
    }

    public boolean canPlaceRoad(int playerID) {
        if (!isEmpty()) return false;

        // Cek apakah salah satu endpoint punya struktur milik player
        if (hasPlayerStructure(v0, playerID) || hasPlayerStructure(v1, playerID)) {
            return true;
        }

        // Cek apakah ada adjacent edge yang punya road milik player
        for (Edge adj : adjacentEdges) {
            if (adj.getRoad() != null && adj.getRoad().getOwner().getId() == playerID) {
                return true;
            }
        }

        return false;
    }

    private boolean hasPlayerStructure(Vertex v, int playerID) {
        // each edge has two endpoints and three adjacent edges.
        return this.v0.getStructure().getType().equals(StructureType.LABORATORIUM)
                && this.v0.getStructure().getOwner().getId() == playerID ||
                this.v0.getStructure().getType().equals(StructureType.POS_PANTAU)
                        && this.v0.getStructure().getOwner().getId() == playerID
                ||
                this.v1.getStructure().getType().equals(StructureType.LABORATORIUM)
                        && this.v0.getStructure().getOwner().getId() == playerID
                ||
                this.v1.getStructure().getType().equals(StructureType.POS_PANTAU)
                        && this.v0.getStructure().getOwner().getId() == playerID
                ||
                adjacentEdges.getFirst().getRoad() != null
                        && adjacentEdges.getFirst().getRoad().getOwner().getId() == playerID
                ||
                adjacentEdges.get(1).getRoad() != null && adjacentEdges.get(1).getRoad().getOwner().getId() == playerID
                ||
                adjacentEdges.getLast().getRoad() != null
                        && adjacentEdges.getLast().getRoad().getOwner().getId() == playerID;
    }
}