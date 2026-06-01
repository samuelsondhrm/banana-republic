package org.bananarepublic.api.board;

/**
 * Represents the position of a vertex on the board.
 */
public class VertexPos {
    public enum Orientation {
        /**
         * North of the central Hex. Visually ^
         */
        NORTH,

        /**
         * South of the central Hex. Visually v
         */
        SOUTH
    }

    private final Hex coordinate;
    private final Orientation orientation;

    /**
     * Constructs a VertexPos with the specified Hex coordinate and orientation.
     *
     * @param coordinate  The central Hex coordinate that the vertex is associated
     *                    with.
     * @param orientation The orientation of the vertex relative to the central Hex.
     */
    public VertexPos(Hex coordinate, Orientation orientation) {
        this.coordinate = coordinate;
        this.orientation = orientation;
    }

    public Hex coordinate() {
        return coordinate;
    }

    public Orientation orientation() {
        return orientation;
    }
}
