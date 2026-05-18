package org.bananarepublic.core.board;

/**
 * this class models the location of tile in a given hexagonal board
 */
public class VertexLocation extends Location {
    private final int orientation;

    /**
     * Constructor:
     * @param x xCoord
     * @param y yCoord
     * @param o orientation (top or bottom)
     */
    public VertexLocation (int x, int y, int o) {
        super(x, y);
        orientation = o;
    }

    /**
     * Getter for orientation
     * @return orientation
     */
    public int getOrientation() {
        return orientation;
    }
}