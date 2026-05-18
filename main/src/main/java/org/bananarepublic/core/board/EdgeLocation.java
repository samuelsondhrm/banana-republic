package org.bananarepublic.core.board;

public class EdgeLocation extends Location{
    public enum EdgeOrientation{
        TOP_LEFT,
        TOP_RIGHT,
        LEFT,
        RIGHT
    }
    private final EdgeOrientation orientation; // 0 = top left, 1 = top right, 2 = right
    /**
     * Constructor:
     * @param x xCoord
     * @param y yCoord
     * @param o orientation
     */
    public EdgeLocation(int x, int y, EdgeOrientation o){
        super(x ,y);
        orientation = o;
    }

    /**
     * Getter orientation
     * @return orientation
     */
    public EdgeOrientation getOrientation() {
        return orientation;
    }


}