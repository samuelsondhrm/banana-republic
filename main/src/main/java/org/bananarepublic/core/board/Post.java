package org.bananarepublic.core.board;

/**
 * Pos Pantau is a structure that can be built on a vertex
 */
public class Post extends Structure {

    /**
     * Constructor for Post (Pos Pantau)
     * @param loc vertex location where the post is placed
     */
    public Post(Vertex loc){
        setLocation(loc);
        setType(StructureType.POS_PANTAU);
    }
}