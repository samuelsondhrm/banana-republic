package org.bananarepublic.core.board;

/**
 * this class models the location of tile in a given hexagonal board
 */
public class VertexLocation extends Location {

    public enum VertexOrientation{
        TOP,
        BOTTOM
    }
    private final VertexOrientation orientation;

    /**
     * Constructor:
     * @param x xCoord
     * @param y yCoord
     * @param o orientation enum
     */
    public VertexLocation (int x, int y, VertexOrientation o) {
        super(x, y);
        orientation = o;
    }

    /**
     * Getter for orientation
     * @return orientation
     */
    public VertexOrientation getOrientation() {
        return orientation;
    }
}