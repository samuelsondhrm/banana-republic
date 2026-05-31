package org.bananarepublic.core.board;

import org.bananarepublic.core.game.ResourceType;

/**
 * Enum representing the terrain types of tiles on the board
 */
public enum TerrainType {
    /** Hutan (Forest) terrain - produces Kayu */
    HUTAN (ResourceType.KAYU, "forest-tile.png"),
    /** Bukit (Hills) terrain - produces Batu Bata */
    BUKIT (ResourceType.BATU_BATA, "brick-hill-tile.png"),
    /** Ladang (Fields) terrain - produces Gandum */
    LADANG (ResourceType.GANDUM, "wheat-field-tile.png"),
    /** Gunung (Mountains) terrain - produces Bijih */
    GUNUNG (ResourceType.BIJIH, "ore-mine-tile.png"),
    /** Kebun Pisang (Banana Plantation) terrain - produces Pisang */
    KEBUN_PISANG (ResourceType.PISANG, "banana-field-tile.png"),
    /** Gurun (Desert) terrain - produces no resources, has Nimon Ungu */
    GURUN (null, "desert-tile.png");

    /**
     * Resource type produced by this terrain
     */
    private final ResourceType resource;

    /**
     * Asset filename for this terrain type
     */
    private final String assetFile;

    /**
     * Constructor for TerrainType
     * 
     * @param resource the resource type produced, null for desert
     * @param assetFile the image file name for the tile asset
     */
    TerrainType(ResourceType resource, String assetFile) {
        this.resource = resource;
        this.assetFile = assetFile;
    }

    /**
     * Getter for asset file name
     * @return asset file name string
     */
    public String getAssetFile() {
        return assetFile;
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