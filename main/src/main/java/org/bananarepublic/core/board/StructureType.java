package org.bananarepublic.core.board;

/**
 * Enum representing the types of structures that can be built on vertices
 */
public enum StructureType {
    /** Laboratorium structure type */
    LABORATORIUM(2),
    /** Pos Pantau structure type */
    POS_PANTAU(1);

    /**
     * Number of resources given per production roll
     */
    private final int resourceCount;

    /**
     * Constructor for StructureType
     * 
     * @param count number of resources given per roll
     */
    StructureType(int count) {
        this.resourceCount = count;
    }

    /**
     * Getter for resource count
     * 
     * @return number of resources given per roll
     */
    public int getResourceCount() {
        return resourceCount;
    }
}