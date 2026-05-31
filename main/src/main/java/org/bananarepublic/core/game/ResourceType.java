package org.bananarepublic.core.game;

/**
 * Enum representing the resource types available in the game
 */
public enum ResourceType {
    /** Kayu (Wood) resource */
    KAYU("Wood", "a wood"),
    /** Batu Bata (Brick) resource */
    BATU_BATA("Brick", "a brick"),
    /** Gandum (Wheat) resource */
    GANDUM("Wheat", "a wheat"),
    /** Bijih (Ore) resource */
    BIJIH("Ore", "an ore"),
    /** Pisang (Banana) resource */
    PISANG("Banana", "a banana");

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