package org.bananarepublic.core.board;

/**
 * models pos pantau
 */

public class Post extends Structure {

    public Post(VertexLocation loc){
        setLocation(loc);
        setType(StructureType.POS_PANTAU);
    }
    @Override
    public void giveResources(StructureType type){
        System.out.println("Stub");
    }
}