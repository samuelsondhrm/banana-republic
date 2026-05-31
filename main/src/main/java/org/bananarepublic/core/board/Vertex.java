package org.bananarepublic.core.board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;

/**
 * Vertex represents an intersection point on the board where structures can be
 * built
 */
public class Vertex {
    /**
     * Orientation of a vertex relative to its tile
     */
    public enum Orientation {
        TOP, BOTTOM
    }

    /**
     * Unique identifier for the vertex
     */
    private final String id;

    /**
     * Orientation of the vertex (TOP or BOTTOM)
     */
    @SuppressWarnings("unused")
    private final Orientation orientation;

    /**
     * Structure built on this vertex, null if empty
     */
    private Structure structure = null;

    /**
     * Whether this vertex is on the coast
     */
    private boolean isCoastal = false;

    /**
     * List of vertices adjacent to this vertex
     */
    private final List<Vertex> adjacentVertices;

    /**
     * List of edges adjacent to this vertex
     */
    private final List<Edge> adjacentEdges;

    /**
     * List of tiles adjacent to this vertex
     */
    private final List<Tile> adjacentTiles = new ArrayList<>();

    /**
     * Constructor for Vertex
     * 
     * @param id unique identifier
     * @param o  orientation of vertex
     */
    public Vertex(String id, Orientation o) {
        this.adjacentVertices = new ArrayList<>();
        this.adjacentEdges = new ArrayList<>();
        this.id = id;
        this.orientation = o;
    }

    /**
     * Checks if vertex has no structure
     * 
     * @return true if no structure is built
     */
    public boolean isEmpty() {
        return structure == null;
    }

    /**
     * Getter for structure
     * 
     * @return Structure
     */
    public Structure getStructure() {
        return structure;
    }

    /**
     * Checks if vertex has a structure
     * 
     * @return true if a structure is built
     */
    public boolean hasStructure() {
        return structure != null;
    }

    /**
     * Sets the structure on this vertex
     * 
     * @param s structure to place
     */
    public void setStructure(Structure s) {
        structure = s;
    }

    /**
     * Checks if the structure on this vertex is owned by a player
     * 
     * @param p player to check ownership
     * @return true if owned by the player
     */
    public boolean isOwnedBy(Player p) {
        return !isEmpty() && structure.getOwner() == p;
    }

    /**
     * Checks if any adjacent vertex has a structure
     * 
     * @return true if an adjacent vertex has a structure
     */
    public boolean hasAdjacentStructure() {
        for (Vertex v : adjacentVertices) {
            if (!v.isEmpty())
                return true;
        }
        return false;
    }

    public boolean hasAdjacentPosts() {
        for (Vertex v : adjacentVertices) {
            if (v.getStructure() != null && v.getStructure().getType() == StructureType.POS_PANTAU) {
                return true;
            }
        }
        return false;
    }

    public boolean hasAdjacentLabs() {
        for (Vertex v : adjacentVertices) {
            if (v.getStructure() != null && v.getStructure().getType() == StructureType.LABORATORIUM) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds an adjacent edge to this vertex
     * 
     * @param e edge to add
     */
    public void addAdjacentEdge(Edge e) {
        if (!adjacentEdges.contains(e))
            adjacentEdges.add(e);
    }

    /**
     * Adds an adjacent vertex to this vertex
     * 
     * @param v vertex to add
     */
    public void addAdjacentVertex(Vertex v) {
        if (v != this && !adjacentVertices.contains(v))
            adjacentVertices.add(v);
    }

    /**
     * Getter for adjacent vertices
     * 
     * @return list of adjacent vertices
     */
    public List<Vertex> getAdjacentVertices() {
        return adjacentVertices;
    }

    /**
     * Adds a tile to the adjacent tiles list
     * 
     * @param t tile to add
     */
    void addAdjacentTile(Tile t) {
        if (t != null && !adjacentTiles.contains(t))
            adjacentTiles.add(t);
    }

    /**
     * Getter for adjacent tiles
     * 
     * @return unmodifiable list of adjacent tiles
     */
    public List<Tile> getAdjacentTiles() {
        return Collections.unmodifiableList(adjacentTiles);
    }

    /**
     * Getter for adjacent edges
     * 
     * @return list of adjacent edges
     */
    public List<Edge> getAdjacentEdges() {
        return adjacentEdges;
    }

    /**
     * Checks if this vertex is connected to a road owned by a player
     * 
     * @param p player to check
     * @return true if connected to a road owned by player
     */
    public boolean isConnectedToRoad(Player p) {
        for (Edge e : adjacentEdges)
            if (!e.isEmpty() && e.getRoad().getOwner() == p)
                return true;
        return false;
    }

    /**
     * Checks if this vertex is coastal
     * 
     * @return true if coastal
     */
    public boolean isCoastal() {
        return isCoastal;
    }

    /**
     * Sets whether this vertex is coastal
     * 
     * @param c coastal flag
     */
    public void setCoastal(boolean c) {
        this.isCoastal = c;
    }

    /**
     * Getter for vertex id
     * 
     * @return unique identifier string
     */
    public String getId() {
        return id;
    }

    public boolean canPlacePost(int playerID) {
        if (!hasAdjacentStructure()) {
            for (Edge e : adjacentEdges) {
                if (e.getRoad() != null && e.getRoad().getOwner().getId() == playerID) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean canPlaceLab(int playerID) {
        return structure != null
            && structure.getType() == StructureType.POS_PANTAU
            && structure.getOwner().getId() == playerID;
    }

    public void placePost(Player p) {
        this.structure = new Post(this, p);
    }

    public void placeLab(Player p) {
        this.structure = new Lab(this, p);
    }

    public Map<Integer, Map<ResourceType, Integer>> notifyResource(ResourceType type) {
        return this.structure.collectResource(type);
    }

}