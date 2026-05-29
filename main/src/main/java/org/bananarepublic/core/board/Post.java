package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;

import java.util.HashMap;
import java.util.Map;

/**
 * Pos Pantau is a structure that can be built on a vertex
 */
public class Post extends Structure implements Building{

    /**
     * Constructor for Post (Pos Pantau)
     * @param loc vertex location where the post is placed
     */
    public Post(Vertex loc, Player p){
        setLocation(loc);
        setOwner(p);
        setType(StructureType.POS_PANTAU);
    }
    @Override
    public Map<Integer, Map<ResourceType, Integer>> collectResource(ResourceType resource){
        Map<ResourceType, Integer> resourceCount = new HashMap<>();
        resourceCount.put(resource, 1);
        Map<Integer, Map<ResourceType, Integer>> playerResource = new HashMap<>();
        playerResource.put(getOwner().getId(), resourceCount);
        return playerResource;
    }
}