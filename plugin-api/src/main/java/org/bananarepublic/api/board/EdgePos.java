package org.bananarepublic.api.board;

import java.util.Objects;

/**
 * Represents the position of an edge on the board.
 */
public class EdgePos {
    /**
     * Orientation represents the Orientation enum.
     */
    public enum Orientation {
        /**
         * 30/210 degrees from positive x-axis. Visually /
         */
        NORTH_WEST,

        /**
         * 90/270 degrees from positive x-axis. Visually |
         */
        WEST,

        /**
         * 150/330 degrees from positive x-axis. Visually \
         */
        SOUTH_WEST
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
     * Constructs an EdgePos with the specified Hex coordinate and orientation.
     *
     * @param coordinate  The central Hex coordinate that the edge is associated
     *                    with.
     * @param orientation The orientation of the edge relative to the central Hex.
     */
    public EdgePos(Hex coordinate, Orientation orientation) {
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
        if (!(other instanceof EdgePos pos)) {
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
