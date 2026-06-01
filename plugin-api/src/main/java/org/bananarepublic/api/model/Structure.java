package org.bananarepublic.api.model;

/**
 * Class representing a structure built on a vertex
 * Has owner (Player), location (Vertex), and type (StructureType)
 */
public class Structure {
    public enum Type {
        WATCH_TOWER("Pos Pantau"),
        LABORATORY("Laboratorium");

        private final String displayName;

        Type(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Player who owns this structure
     */
    private Player owner;
    private final Harbor harbor;
    private Type type = Type.WATCH_TOWER;

    /**
     * Create a structure with the given owner
     * 
     * @param owner
     * @param harbor
     * @param type
     */
    public Structure(Type type, Player owner, Harbor harbor) {
        this.type = type;
        this.owner = owner;
        this.harbor = harbor;
    }

    /**
     * Default to watch tower
     * 
     * @param owner
     * @param harbor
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

    public Harbor getHarbor() {
        return harbor;
    }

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

    public Type getType() {
        return type;
    }

    public Type type() {
        return type;
    }

    public void upgrade() {
        if (type == Type.WATCH_TOWER) {
            type = Type.LABORATORY;
        }
    }
}