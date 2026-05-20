package org.bananarepublic.core.board;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tile represents a single tile in hex grid
 */
public class Tile {
    private final int gridX;
    private final int gridY;
    private int number = 0; // determines dice number
    private boolean hasNimonUngu = false;
    private TerrainType type;

    private final List<Vertex> adjacentVertices = new ArrayList<>();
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

    public void addVertex(Vertex v) {
        if (!adjacentVertices.contains(v)) adjacentVertices.add(v);
    }

    /**
     * Constructor, for boolean of hasNimonUngu:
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
     * Construtor, defaults type to null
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

    public int getGridX() {
        return gridX;
    }

    public int getGridY() {
        return gridY;
    }
    public void linkTileVertex(Vertex v){
        this.addVertex(v);
    }

    public void addEdge(Edge e) {
        if (!adjacentEdges.contains(e)) adjacentEdges.add(e);
    }

    public List<Vertex> getAdjacentVertices() {
        return adjacentVertices;
    }
    public List<Edge> getAdjacentEdges() {
        return adjacentEdges;
    }

    public void setType(TerrainType type) {
        this.type = type;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
