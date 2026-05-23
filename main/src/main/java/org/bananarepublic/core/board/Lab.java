package org.bananarepublic.core.board;

/**
 * Lab (Laboratorium) is a structure that can be built on a vertex
 */
public class Lab extends Structure {

    /**
     * Constructor for Lab (Laboratorium)
     * @param loc vertex location where the lab is placed
     */
    public Lab(Vertex loc){
        setLocation(loc);
        setType(StructureType.LABORATORIUM);
    }

    /**
     * Gives resources to the owner based on structure type
     * @param type of enum StructureType
     */
    @Override
    public void giveResources(StructureType type){
        System.out.println("Stub");
    }
}