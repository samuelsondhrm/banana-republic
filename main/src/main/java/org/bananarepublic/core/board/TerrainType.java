package org.bananarepublic.core.board;

/**
 * Enum representing the terrain types of tiles on the board
 */
public enum TerrainType{
    /** Hutan (Forest) terrain - produces Kayu */
    HUTAN (ResourceType.KAYU),
    /** Bukit (Hills) terrain - produces Batu Bata */
    BUKIT (ResourceType.BATU_BATA),
    /** Ladang (Fields) terrain - produces Gandum */
    LADANG (ResourceType.GANDUM),
    /** Gunung (Mountains) terrain - produces Bijih */
    GUNUNG (ResourceType.BIJIH),
    /** Kebun Pisang (Banana Plantation) terrain - produces Pisang */
    KEBUN_PISANG (ResourceType.PISANG),
    /** Gurun (Desert) terrain - produces no resources, has Nimon Ungu */
    GURUN (null);

    private final ResourceType resource;

    TerrainType(ResourceType resource) {
        this.resource = resource;
    }

    public ResourceType toResource(){
        return resource;
    }
}