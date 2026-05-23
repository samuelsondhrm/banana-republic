package org.bananarepublic.core.board;

/**
 * Enum representing the types of structures that can be built on vertices
 */
public enum StructureType{
    /** Laboratorium structure type */
    LABORATORIUM (2),
    /** Pos Pantau structure type */
    POS_PANTAU(1);

    private final int resourceCount;

    StructureType(int count){
        this.resourceCount = count;
    }

    public int getResourceCount() {
        return resourceCount;
    }
}