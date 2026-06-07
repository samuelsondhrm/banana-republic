package org.bananarepublic.api.board;

import java.util.Objects;

/**
 * Represents the position of a vertex on the board.
 */
public class VertexPos {
    /**
     * Orientation represents the Orientation enum.
     */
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

    /**
     * The coordinate.
     */
    private final Hex coordinate;
    /**
     * The orientation.
     */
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

    /**
     * Coordinate.
     *
     * @return the coordinate value
     */
    public Hex coordinate() {
        return coordinate;
    }

    /**
     * Orientation.
     *
     * @return the orientation value
     */
    public Orientation orientation() {
        return orientation;
    }

    /**
     * Equals.
     *
     * @param other the other
     * @return the equals value
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof VertexPos pos)) {
            return false;
        }
        return orientation == pos.orientation && Objects.equals(coordinate, pos.coordinate);
    }

    /**
     * Hash code.
     *
     * @return the hash code value
     */
    @Override
    public int hashCode() {
        return Objects.hash(coordinate, orientation);
    }
}
