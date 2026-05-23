package org.bananarepublic.core.game;


import org.bananarepublic.core.board.ResourceType;
import org.bananarepublic.core.board.Road;
import org.bananarepublic.core.board.Structure;

import java.util.*;

/**
 * Stub for player
 */
public class Player {
    private static final int MAX_POST = 5;
    private static final int MAX_LAB = 4;
    private static final int MAX_ROAD = 15;

    private final String name;
    private final int colorId;

    private final List<Structure> structures = new ArrayList<Structure>();

    private final Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);

    private final List<Road> roads = new ArrayList<>();

    private final Set<Integer> ports = new HashSet<>();


    public Player(String name, int colorId){
        this.name = name;
        this.colorId = colorId;
    }

    public void addResource(ResourceType type, int amount){
        resources.merge(type, amount, Integer::sum);
    }

    public int getResources(ResourceType type) {
        return resources.getOrDefault(type,0);
    }

    public int getTotalResources() {
        return resources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }


}