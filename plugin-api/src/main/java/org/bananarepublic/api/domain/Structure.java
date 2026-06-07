package org.bananarepublic.api.domain;

/**
 * Class representing a structure built on a vertex
 * Has owner (Player), location (Vertex), and type (StructureType)
 */
public class Structure {
    /**
     * Type represents the Type enum.
     */
    public enum Type {
        /**
         * The watch_tower enum constant.
         */
        WATCH_TOWER("Pos Pantau"),
        /**
         * The laboratory enum constant.
         */
        LABORATORY("Laboratorium");

        /**
         * The display name.
         */
        private final String displayName;

        /**
         * Constructs a new Type.
         *
         * @param displayName the display name
         */
        Type(String displayName) {
            this.displayName = displayName;
        }

        /**
         * Gets the display name.
         *
         * @return the get display name value
         */
        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Player who owns this structure
     */
    private Player owner;
    /**
     * The harbor.
     */
    private final Harbor harbor;
    /**
     * The type.
     */
    private Type type = Type.WATCH_TOWER;

    /**
     * Create a structure with the given owner
     * 
     * @param owner  the player that owns the structure
     * @param harbor the harbor attached to the structure, or {@code null}
     * @param type   the structure type
     */
    public Structure(Type type, Player owner, Harbor harbor) {
        this.type = type;
        this.owner = owner;
        this.harbor = harbor;
    }

    /**
     * Default to watch tower
     * 
     * @param owner  the player that owns the structure
     * @param harbor the harbor attached to the structure, or {@code null}
     */
    public Structure(Player owner, Harbor harbor) {
        this.owner = owner;
        this.harbor = harbor;
    }

    /**
     * Getter for owner
     * 
     * @return owner
     */
    public Player getOwner() {
        return owner;
    }

    /**
     * Gets the harbor.
     *
     * @return the get harbor value
     */
    public Harbor getHarbor() {
        return harbor;
    }

    /**
     * Gets the point.
     *
     * @return the get point value
     */
    public int getPoint() {
        switch (type) {
            case WATCH_TOWER:
                return 1;
            case LABORATORY:
                return 2;
            default:
                return 0;
        }
    }

    /**
     * Gets the type.
     *
     * @return the get type value
     */
    public Type getType() {
        return type;
    }

    /**
     * Upgrade.
     */
    public void upgrade() {
        if (type == Type.WATCH_TOWER) {
            type = Type.LABORATORY;
        }
    }
}
