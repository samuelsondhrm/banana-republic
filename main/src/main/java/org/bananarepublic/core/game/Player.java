package org.bananarepublic.core.game;


import org.bananarepublic.core.board.ResourceType;
import org.bananarepublic.core.board.Road;
import org.bananarepublic.core.board.Structure;

import java.util.*;

/**
 * Player represents a player in the game with resources, structures, and roads
 */
public class Player {
    /**
     * Maximum number of Pos Pantau structures a player can build
     */
    private static final int MAX_POST = 5;

    /**
     * Maximum number of Laboratorium structures a player can build
     */
    private static final int MAX_LAB = 4;

    /**
     * Maximum number of roads a player can build
     */
    private static final int MAX_ROAD = 15;

    /**
     * Player's name
     */
    private final String name;

    /**
     * Player's color identifier
     */
    private final int colorId;

    /**
     * List of structures owned by this player
     */
    private final List<Structure> structures = new ArrayList<Structure>();

    /**
     * Map of resource types to their quantities
     */
    private final Map<ResourceType, Integer> resources = new EnumMap<>(ResourceType.class);

    /**
     * List of roads owned by this player
     */
    private final List<Road> roads = new ArrayList<>();

    /**
     * Set of port IDs this player has access to
     */
    private final Set<Integer> ports = new HashSet<>();

    /**
     * Constructor for Player
     * @param name player's name
     * @param colorId player's color identifier
     */
    public Player(String name, int colorId){
        this.name = name;
        this.colorId = colorId;
    }

    /**
     * Adds a resource of a given type and amount to the player's inventory
     * @param type the resource type to add
     * @param amount the quantity to add
     */
    public void addResource(ResourceType type, int amount){
        resources.merge(type, amount, Integer::sum);
    }

    /**
     * Gets the quantity of a specific resource type
     * @param type the resource type to query
     * @return the quantity of the resource, or 0 if not present
     */
    public int getResources(ResourceType type) {
        return resources.getOrDefault(type,0);
    }

    /**
     * Gets the total number of all resources the player has
     * @return sum of all resource quantities
     */
    public int getTotalResources() {
        return resources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }


}