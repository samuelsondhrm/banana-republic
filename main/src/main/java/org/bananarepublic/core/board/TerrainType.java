package org.bananarepublic.core.board;

import org.bananarepublic.core.game.ResourceType;

/**
 * Enum representing the terrain types of tiles on the board
 */
public enum TerrainType {
    /** Hutan (Forest) terrain - produces Kayu */
    HUTAN(ResourceType.KAYU),
    /** Bukit (Hills) terrain - produces Batu Bata */
    BUKIT(ResourceType.BATU_BATA),
    /** Ladang (Fields) terrain - produces Gandum */
    LADANG(ResourceType.GANDUM),
    /** Gunung (Mountains) terrain - produces Bijih */
    GUNUNG(ResourceType.BIJIH),
    /** Kebun Pisang (Banana Plantation) terrain - produces Pisang */
    KEBUN_PISANG(ResourceType.PISANG),
    /** Gurun (Desert) terrain - produces no resources, has Nimon Ungu */
    GURUN(null);

    /**
     * Resource type produced by this terrain
     */
    private final ResourceType resource;

    /**
     * Constructor for TerrainType
     * 
     * @param resource the resource type produced, null for desert
     */
    TerrainType(ResourceType resource) {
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