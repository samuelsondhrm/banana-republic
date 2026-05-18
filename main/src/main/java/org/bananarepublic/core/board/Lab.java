package org.bananarepublic.core.board;

/**
 * models a lab
 */
public class Lab extends Structure {

    public Lab(VertexLocation loc){
        setLocation(loc);
        setType(StructureType.LABORATORIUM);
    }
    @Override
    public void giveResources(StructureType type){
        System.out.println("Stub");
    }
}