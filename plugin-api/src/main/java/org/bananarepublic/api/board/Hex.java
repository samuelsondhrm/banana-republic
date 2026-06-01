package org.bananarepublic.api.board;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Represents a hexagonal coordinate using cube coordinates (q, r, s).
 * 
 * This record implements the cube coordinate system for hexagonal grids where q
 * + r + s = 0.
 * It provides utility methods for navigating and manipulating hexagonal
 * coordinates.
 * 
 * @see <a href=
 *      "https://www.redblobgames.com/grids/hexagons/#coordinates-cube">Red Blob
 *      Games: Hexagonal Grids - Cube Coordinates</a>
 */
public class Hex {
    private final int q;
    private final int r;
    private final int s;

    /**
     * Constructs a Hex with three coordinates (q, r, s).
     * 
     * @param q The q-coordinate
     * @param r The r-coordinate
     * @param s The s-coordinate (derived from q and r, satisfying q + r + s = 0)
     * @throws IllegalArgumentException if the invariant q + r + s = 0 is not
     *                                  satisfied
     */
    public Hex(int q, int r, int s) {
        this.q = q;
        this.r = r;
        this.s = s;
        if (q + r + s != 0) {
            throw new IllegalArgumentException("Invalid cube coordinates: q + r + s must equal 0");
        }
    }

    /**
     * Constructs a Hex with two coordinates (q, r).
     * The s-coordinate is automatically calculated as -q - r to maintain the cube
     * coordinate invariant.
     * 
     * @param q The q-coordinate
     * @param r The r-coordinate
     */
    public Hex(int q, int r) {
        this(q, r, -q - r);
    }

    public int q() {
        return q;
    }

    public int r() {
        return r;
    }

    public int s() {
        return s;
    }

    public static final Hex ORIGIN = new Hex(0, 0, 0);

    /**
     * Enumeration of the six cardinal directions in a hexagonal grid.
     * Each direction is represented by its delta coordinates (dq, dr, ds).
     */
    public enum Direction {
        EAST(1, 0, -1),
        NORTH_EAST(1, -1, 0),
        NORTH_WEST(0, -1, 1),
        WEST(-1, 0, 1),
        SOUTH_WEST(-1, 1, 0),
        SOUTH_EAST(0, 1, -1);

        private final Hex hex;

        Direction(int dq, int dr, int ds) {
            this.hex = new Hex(dq, dr, ds);
        }

        /**
         * Moves a given Hex coordinate in the direction of this enum constant.
         * 
         * @param coord The original Hex coordinate to move from
         * @return A new Hex coordinate that is one step in this direction from the
         *         original coordinate
         */
        public Hex move(Hex coord) {
            return coord.add(hex);
        }

        public Hex getHex() {
            return hex;
        }
    }

    /**
     * Returns a list of Hex instances representing the six cardinal directions as
     * unit vectors.
     * 
     * @return An unmodifiable List containing the six unit vectors for each
     *         cardinal direction
     */
    public static List<Hex> getDirections() {
        return Arrays.stream(Direction.values())
                .map(Direction::getHex)
                .toList();
    }

    /**
     * Generates a list of all 6 adjacent hex coordinates from a given origin.
     * 
     * @param origin The central Hex coordinate
     * @return An unmodifiable List containing the 6 neighboring Hex coordinates
     */
    public static List<Hex> getNeighbors(Hex origin) {
        return Arrays.stream(Hex.Direction.values())
                .map(direction -> direction.move(origin))
                .toList();
    }

    /**
     * Returns the neighboring Hex coordinate in the specified direction from this
     * Hex.
     * 
     * @param direction The direction to move towards
     * @return A new Hex coordinate that is one step in the specified direction from
     *         this Hex
     */
    public Hex getNeighbor(Direction direction) {
        return direction.move(this);
    }

    /**
     * Adds the coordinates of another Hex to this Hex.
     * 
     * @param x The Hex to add
     * @return A new Hex representing the sum of this Hex and the given Hex
     */
    public Hex add(Hex x) {
        return new Hex(q + x.q, r + x.r, s + x.s);
    }

    /**
     * Subtracts the coordinates of another Hex from this Hex.
     * 
     * @param x The Hex to subtract
     * @return A new Hex representing the difference between this Hex and the given
     *         Hex
     */
    public Hex subtract(Hex x) {
        return new Hex(q - x.q, r - x.r, s - x.s);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Hex hex)) {
            return false;
        }
        return q == hex.q && r == hex.r && s == hex.s;
    }

    @Override
    public int hashCode() {
        return Objects.hash(q, r, s);
    }

    @Override
    public String toString() {
        return q + "," + r;
    }
}