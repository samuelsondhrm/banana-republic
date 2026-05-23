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
}