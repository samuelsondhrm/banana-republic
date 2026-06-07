package org.bananarepublic.core.player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.domain.Structure;
import org.bananarepublic.core.card.SpecialCard;
import org.bananarepublic.core.card.VictoryPointCard;

/**
 * DefaultPlayer represents the Default player class.
 */
public class DefaultPlayer implements Player {
    /**
     * The max_roads.
     */
    private static final int MAX_ROADS = 15;
    /**
     * The max_posts.
     */
    private static final int MAX_POSTS = 5;
    /**
     * The max_labs.
     */
    private static final int MAX_LABS = 4;

    /**
     * The id.
     */
    private final int id;
    /**
     * The name.
     */
    private final String name;
    /**
     * The color.
     */
    private final String color;
    /**
     * The active.
     */
    private boolean active = true;

    /**
     * The army count.
     */
    private int armyCount = 0;
    /**
     * The resources.
     */
    private final Map<ResourceType, Integer> resources;
    /**
     * The structures.
     */
    private final Collection<Structure> structures;
    /**
     * The roads.
     */
    private final RoadGraph roads;
    /**
     * The cards.
     */
    private final Collection<DevelopmentCard> cards;

    /**
     * Constructs a new DefaultPlayer.
     *
     * @param id the id
     * @param name the name
     * @param color the color
     * @param board the board
     */
    public DefaultPlayer(int id, String name, String color, Board board) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.resources = new HashMap<>();
        resources.put(ResourceType.WOOD, 0);
        resources.put(ResourceType.BRICK, 0);
        resources.put(ResourceType.GRAIN, 0);
        resources.put(ResourceType.ORE, 0);
        resources.put(ResourceType.BANANA, 0);
        this.structures = new ArrayList<>();
        this.roads = new RoadGraph(board);
        this.cards = new ArrayList<>();
    }

    /**
     * Gets the id.
     *
     * @return the get id value
     */
    @Override
    public int getId() {
        return id;
    }

    /**
     * Gets the name.
     *
     * @return the get name value
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Gets the color.
     *
     * @return the get color value
     */
    @Override
    public String getColor() {
        return color;
    }

    /**
     * Checks if the active.
     *
     * @return the is active value
     */
    @Override
    public boolean isActive() {
        return active;
    }

    /**
     * Sets the active.
     *
     * @param active the active
     */
    @Override
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Gets the resource count.
     *
     * @param type the type
     * @return the get resource count value
     */
    @Override
    public int getResourceCount(ResourceType type) {
        return resources.getOrDefault(type, 0);
    }

    /**
     * Gets the total resource count.
     *
     * @return the get total resource count value
     */
    @Override
    public int getTotalResourceCount() {
        return resources.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * Gets the dev card count.
     *
     * @return the get dev card count value
     */
    @Override
    public int getDevCardCount() {
        return cards.size();
    }

    /**
     * Add resource.
     *
     * @param type the type
     * @param amount the amount
     */
    @Override
    public void addResource(ResourceType type, int amount) {
        resources.put(type, getResourceCount(type) + amount);
    }

    /**
     * Remove resource.
     *
     * @param type the type
     * @param amount the amount
     */
    @Override
    public void removeResource(ResourceType type, int amount) {
        if (getResourceCount(type) < amount) {
            throw new IllegalStateException("Not enough resources to remove");
        }
        resources.put(type, getResourceCount(type) - amount);
    }

    /**
     * Add structure.
     *
     * @param structure the structure
     */
    @Override
    public void addStructure(Structure structure) {
        structures.add(structure);
    }

    /**
     * Remove structure.
     *
     * @param structure the structure
     */
    @Override
    public void removeStructure(Structure structure) {
        structures.remove(structure);
    }

    /**
     * Num roads.
     *
     * @return the num roads value
     */
    @Override
    public int numRoads() {
        return MAX_ROADS - roads.getPlayerRoads().size();
    }

    /**
     * Num posts.
     *
     * @return the num posts value
     */
    @Override
    public int numPosts() {
        int placed = (int) structures.stream()
                .filter(s -> s.getType() == Structure.Type.WATCH_TOWER)
                .count();
        return MAX_POSTS - placed;
    }

    /**
     * Num labs.
     *
     * @return the num labs value
     */
    @Override
    public int numLabs() {
        int placed = (int) structures.stream()
                .filter(s -> s.getType() == Structure.Type.LABORATORY)
                .count();
        return MAX_LABS - placed;
    }

    /**
     * Add road.
     *
     * @param road the road
     */
    @Override
    public void addRoad(Edge road) {
        roads.add(road);
    }

    /**
     * Add card.
     *
     * @param card the card
     */
    @Override
    public void addCard(DevelopmentCard card) {
        cards.add(card);
    }

    /**
     * Remove card.
     *
     * @param card the card
     */
    @Override
    public void removeCard(DevelopmentCard card) {
        cards.remove(card);
    }

    /**
     * Gets the all resources.
     *
     * @return the get all resources value
     */
    @Override
    public Map<ResourceType, Integer> getAllResources() {
        return Collections.unmodifiableMap(resources);
    }

    /**
     * Gets the structures.
     *
     * @return the get structures value
     */
    @Override
    public Collection<Structure> getStructures() {
        return Collections.unmodifiableCollection(structures);
    }

    /**
     * Gets the roads.
     *
     * @return the get roads value
     */
    @Override
    public Collection<Edge> getRoads() {
        return roads.getPlayerRoads();
    }

    /**
     * Gets the cards.
     *
     * @return the get cards value
     */
    @Override
    public Collection<DevelopmentCard> getCards() {
        return Collections.unmodifiableCollection(cards);
    }

    /**
     * Gets the public points.
     *
     * @return the get public points value
     */
    @Override
    public int getPublicPoints() {
        int points = structures.stream()
                .mapToInt(Structure::getPoint)
                .sum();

        for (DevelopmentCard card : cards) {
            if (card instanceof SpecialCard sc) {
                if (sc.getType() == SpecialCard.Type.LONGEST_ROAD
                        || sc.getType() == SpecialCard.Type.LARGEST_ARMY) {
                    points += 2;
                }
            }
        }
        return points;
    }

    /**
     * Gets the secret points.
     *
     * @return the get secret points value
     */
    @Override
    public int getSecretPoints() {
        int points = structures.stream()
                .mapToInt(Structure::getPoint)
                .sum();

        for (DevelopmentCard card : cards) {
            if (card instanceof SpecialCard sc) {
                if (sc.getType() == SpecialCard.Type.LONGEST_ROAD
                        || sc.getType() == SpecialCard.Type.LARGEST_ARMY) {
                    points += 2;
                } else if (sc.getType() == SpecialCard.Type.VICTORY_POINT) {
                    points += 1;
                }
            } else if (card instanceof VictoryPointCard) {
                points += 1;
            }
        }
        return points;
    }

    /**
     * Add army count.
     */
    @Override
    public void addArmyCount() {
        armyCount++;
    }

    /**
     * Gets the army count.
     *
     * @return the get army count value
     */
    @Override
    public int getArmyCount() {
        return armyCount;
    }

    /**
     * Gets the road length.
     *
     * @return the get road length value
     */
    @Override
    public int getRoadLength() {
        return roads.getRoadLength(this);
    }

    /**
     * Can build road.
     *
     * @return the can build road value
     */
    @Override
    public boolean canBuildRoad() {
        return getResourceCount(ResourceType.WOOD) >= 1
                && getResourceCount(ResourceType.BRICK) >= 1;
    }

    /**
     * Can build post.
     *
     * @return the can build post value
     */
    @Override
    public boolean canBuildPost() {
        return getResourceCount(ResourceType.WOOD) >= 1
                && getResourceCount(ResourceType.BRICK) >= 1
                && getResourceCount(ResourceType.GRAIN) >= 1
                && getResourceCount(ResourceType.BANANA) >= 1;
    }

    /**
     * Can build lab.
     *
     * @return the can build lab value
     */
    @Override
    public boolean canBuildLab() {
        return getResourceCount(ResourceType.ORE) >= 3
                && getResourceCount(ResourceType.GRAIN) >= 2;
    }

    /**
     * Can buy development card.
     *
     * @return the can buy development card value
     */
    @Override
    public boolean canBuyDevelopmentCard() {
        return getResourceCount(ResourceType.ORE) >= 1
                && getResourceCount(ResourceType.GRAIN) >= 1
                && getResourceCount(ResourceType.BANANA) >= 1;
    }
}
