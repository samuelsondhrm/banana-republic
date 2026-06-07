package org.bananarepublic.api.domain;

import org.bananarepublic.api.board.VertexPos;

/**
 * Harbor represents a trade harbor on the coast of the board.
 * Harbors allow players to trade resources at favorable ratios.
 */
public class Harbor {
    /**
     * Enum representing the types of harbors and their specialized resource trades
     */
    public enum Type {
        /** General harbor: 3:1 trade ratio for any resource */
        GENERAL(""),
        /** Kayu (Wood) specialized harbor: 2:1 trade ratio */
        WOOD("tree-icon.png"),
        /** Batu Bata (Brick) specialized harbor: 2:1 trade ratio */
        BRICK("brick-icon.png"),
        /** Gandum (Wheat) specialized harbor: 2:1 trade ratio */
        GRAIN("wheat-icon.png"),
        /** Bijih (Ore) specialized harbor: 2:1 trade ratio */
        ORE("ore-icon.png"),
        /** Pisang (Banana) specialized harbor: 2:1 trade ratio */
        BANANA("banana-icon.png");

        /**
         * The icon file.
         */
        private final String iconFile;

        /**
         * Constructs a new Type.
         *
         * @param iconFile the icon file
         */
        Type(String iconFile) {
            this.iconFile = iconFile;
        }

        /**
         * Gets the icon file.
         *
         * @return the get icon file value
         */
        public String getIconFile() {
            return iconFile;
        }
    }

    /**
     * The type of this harbor
     */
    private final Type type;

    /**
     * First vertex connected to this harbor
     */
    private VertexPos v0;

    /**
     * Second vertex connected to this harbor
     */
    private VertexPos v1;

    /**
     * Constructor for Harbor
     * 
     * @param type the harbor type determining trade ratio
     * @param v0   first adjacent coastal vertex
     * @param v1   second adjacent coastal vertex
     */
    public Harbor(Type type, VertexPos v0, VertexPos v1) {
        this.type = type;
        this.v0 = v0;
        this.v1 = v1;
    }

    /**
     * Gets the trade ratio for a given resource at this harbor
     * 
     * @param resource the resource type to trade
     * @return 3 for general, 2 for specialized match, 4 for no match
     */
    public int getTradeRatio(ResourceType resource) {
        if (type == Type.GENERAL)
            return 3;
        if (type.name().equals(resource.name()))
            return 2;

        return 4;
    }

    /**
     * Getter for harbor type
     * 
     * @return the harbor type
     */
    public Type getType() {
        return type;
    }

    /**
     * Getter for first vertex
     * 
     * @return first vertex
     */
    public VertexPos getV0() {
        return v0;
    }

    /**
     * Getter for second vertex
     * 
     * @return second vertex
     */
    public VertexPos getV1() {
        return v1;
    }
}