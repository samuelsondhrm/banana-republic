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

    /**
     * The name.
     */
    private final String name;
    /**
     * The description.
     */
    private final String description;

    /**
     * Constructs a new ResourceType.
     *
     * @param name the name
     * @param description the description
     */
    private ResourceType(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * To fancy string.
     *
     * @return the to fancy string value
     */
    public String toFancyString() {
        return description;
    }

    /**
     * To string.
     *
     * @return the to string value
     */
    @Override
    public String toString() {
        return this.name;
    }
}