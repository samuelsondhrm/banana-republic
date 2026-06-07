package org.bananarepublic.api.board;

import org.bananarepublic.api.domain.ResourceType;

/**
 * Tile represents a single tile in hex grid
 */
public class Tile {
    /**
     * Enum representing the terrain types of tiles on the board
     */
    public enum Type {
        /**
         * Hutan (Forest) terrain - produces Kayu
         */
        FOREST(ResourceType.WOOD),

        /**
         * Bukit (Hills) terrain - produces Batu Bata
         */
        HILL(ResourceType.BRICK),

        /**
         * Ladang (Fields) terrain - produces Gandum
         */
        FIELD(ResourceType.GRAIN),

        /**
         * Gunung (Mountains) terrain - produces Bijih
         */
        MOUNTAIN(ResourceType.ORE),

        /**
         * Kebun Pisang (Banana Garden) terrain - produces Pisang
         */
        GARDEN(ResourceType.BANANA),

        /**
         * Gurun (Desert) terrain - produces no resources, has Nimon Ungu
         */
        DESERT(null);

        /**
         * Resource type produced by this terrain
         */
        private final ResourceType resource;

        /**
         * Constructor for TerrainType
         * 
         * @param resource the resource type produced, null for desert
         */
        Type(ResourceType resource) {
            this.resource = resource;
        }

        /**
         * Converts this terrain type to the resource it produces
         * 
         * @return the ResourceType produced, or null for desert
         */
        public ResourceType toResource() {
            return resource;
        }
    }

    /**
     * Hex coordinate of the tile on the board
     */
    private final Hex coordinate;

    /**
     * Dice number associated with the tile
     */
    private final int number;

    /**
     * Whether the tile has Nimon Ungu (desert robber)
     */
    private boolean hasPurpleNimon = false;

    /**
     * Terrain type of the tile
     */
    private final Type type;

    /**
     * Constructor for tile with given coordinate
     *
     * @param coordinate Hex coordinate of the tile
     * @param number     Dice number associated with the tile
     * @param type       Terrain type of the tile
     */
    public Tile(Hex coordinate, int number, Type type) {
        this.coordinate = coordinate;
        this.number = number;
        this.type = type;
    }

    /**
     * Getter for Tile number
     * 
     * @return tile's number
     */
    public int number() {
        return number;
    }

    /**
     * Getter for tile's type
     * 
     * @return ENUM type
     */
    public Type type() {
        return type;
    }

    /**
     * Getter for boolean has nimon ungu
     * 
     * @return boolean
     */
    public boolean hasPurpleNimon() {
        return hasPurpleNimon;
    }

    /**
     * Setter for hasPurpleNimon boolean
     * 
     * @param has boolean
     */
    public void setPurpleNimon(boolean has) {
        this.hasPurpleNimon = has;
    }

    /**
     * Getter for tile coordinate
     * 
     * @return Hex coordinate of the tile
     */
    public Hex coordinate() {
        return coordinate;
    }
}