package org.bananarepublic.core.board;

/**
 * Modelling location for tile
 */
public class Location {
    private final int xCoord;
    private final int yCoord;

    /**
     *
     * @param x xCoord
     * @param y yCoord
     */
    public Location(int x, int y) {
        this.xCoord = x;
        this.yCoord = y;
    }

    /**
     * Getter for Location x coordinate
     * @return xCoord
     */
    public int getxCoord() {
        return xCoord;
    }

    /**
     * Getter for Location y coordinate
     * @return yCoord
     */
    public int getyCoord() {
        return yCoord;
    }
}