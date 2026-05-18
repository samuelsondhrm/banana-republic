package org.bananarepublic.core.board;


/**
 * Tile represents a single tile in hex grid
 */
public class Tile {
    private int number = 0; // determines dice number
    private Location location;
    private boolean hasNimonUngu = false;
    private final TerrainType type;
    /*
     * Possible values:
     * Hutan
     * Bukit
     * Ladang
     * Gunung
     * Kebun Pisang
     * Gurun
     */

    /**
     * Constructor:
     * @param x x coord
     * @param y y coord
     * @param n num of tile
     * @param type resource type
     */
    public Tile(int x, int y, int n, TerrainType type){
        this.location = new Location(x, y);
        this.number = n;
        this.type = type;
    }

    /**
     * Constructor, for type name :
     * @param type tile type
     */
    public Tile(TerrainType type){
        this.type = type;
    }

    /**
     * Constructor, for boolean of hasNimonUngu:
     * @param type tile type
     * @param hasU boolean hasNimonUngu
     */
    public Tile(TerrainType type, boolean hasU){
        this.type = type;
        this.hasNimonUngu = hasU;
    }

    /**
     * Getter for Tile number
     * @return tile's number
     */
    public int getNumber() {
        return number;
    }

    /**
     * Getter for tile's location
     * @return Location object
     */
    public Location getLocation() {
        return location;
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
         this.hasNimonUngu = true;
    }
}
