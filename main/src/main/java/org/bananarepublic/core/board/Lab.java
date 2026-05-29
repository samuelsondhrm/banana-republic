package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;

import java.util.HashMap;
import java.util.Map;

/**
 * Lab (Laboratorium) is a structure that can be built on a vertex
 */
public class Lab extends Structure implements Building {

    /**
     * Constructor for Lab (Laboratorium)
     * @param loc vertex location where the lab is placed
     */
    public Lab(Vertex loc, Player p){
        setLocation(loc);
        this.setOwner(p);
        setType(StructureType.LABORATORIUM);
    }
    public Map<Integer, Map<ResourceType, Integer>> collectResource(ResourceType resource){
        Map<ResourceType, Integer> resourceCount = new HashMap<>();
        resourceCount.put(resource, 2);
        Map<Integer, Map<ResourceType, Integer>> playerResource = new HashMap<>();
        playerResource.put(getOwner().getId(), resourceCount);
        return playerResource;
    }
}