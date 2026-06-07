package org.bananarepublic.api.domain;

/**
 * Enum representing the resource types available in the game
 */
public enum ResourceType {
    /** Kayu (Wood) resource */
    WOOD("Wood", "a wood"),
    /** Batu Bata (Brick) resource */
    BRICK("Brick", "a brick"),
    /** Gandum (Wheat) resource */
    GRAIN("Wheat", "a wheat"),
    /** Bijih (Ore) resource */
    ORE("Ore", "an ore"),
    /** Pisang (Banana) resource */
    BANANA("Banana", "a banana");

    private final String name;
    private final String description;

    private ResourceType(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String toFancyString() {
        return description;
    }

    @Override
    public String toString() {
        return this.name;
    }
}