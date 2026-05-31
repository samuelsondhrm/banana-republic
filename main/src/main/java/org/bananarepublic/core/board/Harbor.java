package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;

/**
 * Harbor represents a trade harbor on the coast of the board.
 * Harbors allow players to trade resources at favorable ratios.
 */
public class Harbor {
    /**
     * Enum representing the types of harbors and their specialized resource trades
     */
    public enum HarborType {
        /** General harbor: 3:1 trade ratio for any resource */
        GENERAL(""),
        /** Kayu (Wood) specialized harbor: 2:1 trade ratio */
        KAYU("tree-icon.png"),
        /** Batu Bata (Brick) specialized harbor: 2:1 trade ratio */
        BATU_BATA("brick-icon.png"),
        /** Gandum (Wheat) specialized harbor: 2:1 trade ratio */
        GANDUM("wheat-icon.png"),
        /** Bijih (Ore) specialized harbor: 2:1 trade ratio */
        BIJIH("ore-icon.png"),
        /** Pisang (Banana) specialized harbor: 2:1 trade ratio */
        PISANG("banana-icon.png");

        private final String iconFile;

        HarborType(String iconFile) {
            this.iconFile = iconFile;
        }

        public String getIconFile() {
            return iconFile;
        }
    }

    /**
     * The type of this harbor
     */
    private final HarborType type;

    /**
     * First vertex connected to this harbor
     */
    private Vertex v0;

    /**
     * Second vertex connected to this harbor
     */
    private Vertex v1;

    /**
     * Constructor for Harbor
     * 
     * @param type the harbor type determining trade ratio
     * @param v0   first adjacent coastal vertex
     * @param v1   second adjacent coastal vertex
     */
    public Harbor(HarborType type, Vertex v0, Vertex v1) {
        this.type = type;
        if (this.v0 == null)
            this.v0 = v0;
        if (this.v1 == null)
            this.v1 = v1;
        v0.setCoastal(true);
        v1.setCoastal(true);
    }

    /**
     * Gets the trade ratio for a given resource at this harbor
     * 
     * @param resource the resource type to trade
     * @return 3 for general, 2 for specialized match, 4 for no match
     */
    public int getTradeRatio(ResourceType resource) {
        if (type == HarborType.GENERAL)
            return 3;
        if (type.name().matches(resource.name()))
            return 2;

        return 4;
    }

    /**
     * Checks if a player can access this harbor through their structures
     * 
     * @param p player to check
     * @return true if the player has structures on both harbor vertices
     */
    public boolean accessibleByPlayer(Player p) {
        return !v0.isEmpty() && v0.getStructure().getOwner() == p ||
                !v1.isEmpty() && v1.getStructure().getOwner() == p;
    }

    /**
     * Getter for harbor type
     * 
     * @return the harbor type
     */
    public HarborType getType() {
        return type;
    }

    /**
     * Getter for first vertex
     * 
     * @return first vertex
     */
    public Vertex getV0() {
        return v0;
    }

    /**
     * Getter for second vertex
     * 
     * @return second vertex
     */
    public Vertex getV1() {
        return v1;
    }
}