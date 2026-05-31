package org.bananarepublic.core.board;

/**
 * Vertex represents an intersection point on the board where structures can be
 * built
 */
public class Vertex {
    /**
     * Vertex canonical position on the board
     */
    private final VertexPos position;

    /**
     * Structure built on this vertex, null if empty
     */
    private Structure structure = null;

    /**
     * Constructor for Vertex
     * 
     * @param pos       position of the vertex
     * @param isCoastal whether the vertex is on the coast
     */
    public Vertex(VertexPos pos) {
        this.position = pos;
    }

    /**
     * Getter for structure
     * 
     * @return Structure
     */
    public Structure getStructure() {
        return structure;
    }

    /**
     * Checks if vertex has a structure
     * 
     * @return true if a structure is built
     */
    public boolean hasStructure() {
        return structure != null;
    }

    /**
     * Sets the structure on this vertex
     * 
     * @param s structure to place
     */
    public void setStructure(Structure s) {
        structure = s;
    }

    /**
     * Getter for vertex position
     * 
     * @return position of the vertex
     */
    public VertexPos position() {
        return position;
    }
}