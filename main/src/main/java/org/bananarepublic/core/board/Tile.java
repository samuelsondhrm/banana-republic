package org.bananarepublic.core.board;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tile represents a single tile in hex grid
 */
public class Tile {
    /**
     * X coordinate of the tile in the grid
     */
    private final int gridX;

    /**
     * Y coordinate of the tile in the grid
     */
    private final int gridY;

    /**
     * Dice number associated with the tile
     */
    private int number = 0;

    /**
     * Whether the tile has Nimon Ungu (desert robber)
     */
    private boolean hasNimonUngu = false;

    /**
     * Terrain type of the tile
     */
    private TerrainType type;

    /**
     * List of vertices adjacent to this tile
     */
    private final List<Vertex> adjacentVertices = new ArrayList<>();

    /**
     * List of edges adjacent to this tile
     */
    private final List<Edge> adjacentEdges = new ArrayList<>();

    /**
     * Constructor:
     * @param gridX x coord
     * @param gridY y coord
     * @param n num of tile
     * @param type resource type
     */
    public Tile(int gridX, int gridY, int n, TerrainType type){
        this.gridX = gridX;
        this.gridY = gridY;
        this.number = n;
        this.type = type;
    }

    /**
     * Adds a vertex to the tile's adjacent vertices
     * @param v vertex to add
     */
    public void addVertex(Vertex v) {
        if (!adjacentVertices.contains(v)) adjacentVertices.add(v);
    }

    /**
     * Constructor, for boolean of hasNimonUngu:
     * @param gridX x coord
     * @param gridY y coord
     * @param type tile type
     * @param hasU boolean hasNimonUngu
     */
    public Tile(int gridX, int gridY, TerrainType type, boolean hasU){
        this.gridX = gridX;
        this.gridY = gridY;
        this.type = type;
        this.hasNimonUngu = hasU;
    }

    /**
     * Constructor, defaults type to null
     * @param gridX x coord
     * @param gridY y coord
     */
    public Tile(int gridX, int gridY){
        this.gridX = gridX;
        this.gridY = gridY;
        this.type = null;
    }

    /**
     * Getter for Tile number
     * @return tile's number
     */
    public int getNumber() {
        return number;
    }


    /**
     * Getter for tile's type
     * @return ENUM type
     */
    public TerrainType getType() {
        return type;
    }

    /**
     * Getter for boolean has nimon ungu
     * @return boolean
     */
    public boolean hasNimonUngu(){
        return hasNimonUngu;
    }

    /**
     * Setter for hasNimonUngu boolean
     * @param hasU boolean
     */
    public void setNimonUngu(boolean hasU){
         this.hasNimonUngu = hasU;
    }

    /**
     * Getter for grid X coordinate
     * @return x coordinate
     */
    public int getGridX() {
        return gridX;
    }

    /**
     * Getter for grid Y coordinate
     * @return y coordinate
     */
    public int getGridY() {
        return gridY;
    }

    /**
     * Links this tile to a vertex and adds the vertex to adjacent list
     * @param v vertex to link
     */
    public void linkTileVertex(Vertex v){
        this.addVertex(v);
    }

    /**
     * Adds an edge to the tile's adjacent edges
     * @param e edge to add
     */
    public void addEdge(Edge e) {
        if (!adjacentEdges.contains(e)) adjacentEdges.add(e);
    }

    /**
     * Getter for adjacent vertices
     * @return list of adjacent vertices
     */
    public List<Vertex> getAdjacentVertices() {
        return adjacentVertices;
    }

    /**
     * Getter for adjacent edges
     * @return list of adjacent edges
     */
    public List<Edge> getAdjacentEdges() {
        return adjacentEdges;
    }

    /**
     * Setter for terrain type
     * @param type terrain type
     */
    public void setType(TerrainType type) {
        this.type = type;
    }

    /**
     * Setter for tile dice number
     * @param number dice number
     */
    public void setNumber(int number) {
        this.number = number;
    }
}