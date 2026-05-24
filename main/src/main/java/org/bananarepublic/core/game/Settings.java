package org.bananarepublic.core.game;

import java.util.Map;

public class Settings {
    public final static int INITIAL_ROADS = 15;
    public final static int INITIAL_POSTS = 5;
    public final static int INITIAL_LABS = 4;

    public final static int NUM_WOOD_TILE = 4;
    public final static int NUM_BRICK_TILE = 3;
    public final static int NUM_WHEAT_TILE = 4;
    public final static int NUM_SHEEP_TILE = 4;
    public final static int NUM_ORE_TILE = 3;
    public final static int NUM_DESERT_TILE = 1;

    public final static int INITIAL_RESOURCES = 1;

    public final static Map<ResourceType, Integer> LAB_COST = Map.of(
            ResourceType.GANDUM, 2,
            ResourceType.BIJIH, 3);
    public final static Map<ResourceType, Integer> ROAD_COST = Map.of(
            ResourceType.BATU_BATA, 1,
            ResourceType.KAYU, 1);
    public final static Map<ResourceType, Integer> DEV_COST = Map.of(
            ResourceType.GANDUM, 1,
            ResourceType.BIJIH, 1,
            ResourceType.PISANG, 1);
    public final static Map<ResourceType, Integer> POST_COST = Map.of(
            ResourceType.BATU_BATA, 1,
            ResourceType.GANDUM, 1,
            ResourceType.KAYU, 1,
            ResourceType.PISANG, 1);
}
