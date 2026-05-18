package org.bananarepublic.core.board;

public class EdgeLocation extends Location{
    private final int orientation; // 0 = top left, 1 = top right, 2 = right

    /**
     * Constructor:
     * @param x xCoord
     * @param y yCoord
     * @param o orientation
     */
    public EdgeLocation(int x, int y, int o){
        super(x ,y);
        orientation = o;
    }

    /**
     * Getter orientation
     * @return orientationm
     */
    public int getOrientation() {
        return orientation;
    }


}