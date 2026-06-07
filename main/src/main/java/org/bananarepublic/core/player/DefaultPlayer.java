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

public class DefaultPlayer implements Player {
    private static final int MAX_ROADS = 15;
    private static final int MAX_POSTS = 5;
    private static final int MAX_LABS = 4;

    private final int id;
    private final String name;
    private final String color;
    private boolean active = true;

    private int armyCount = 0;
    private final Map<ResourceType, Integer> resources;
    private final Collection<Structure> structures;
    private final RoadGraph roads;
    private final Collection<DevelopmentCard> cards;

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

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getColor() {
        return color;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public int getResourceCount(ResourceType type) {
        return resources.getOrDefault(type, 0);
    }

    @Override
    public int getTotalResourceCount() {
        return resources.values().stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public int getDevCardCount() {
        return cards.size();
    }

    @Override
    public void addResource(ResourceType type, int amount) {
        resources.put(type, getResourceCount(type) + amount);
    }

    @Override
    public void removeResource(ResourceType type, int amount) {
        if (getResourceCount(type) < amount) {
            throw new IllegalStateException("Not enough resources to remove");
        }
        resources.put(type, getResourceCount(type) - amount);
    }

    @Override
    public void addStructure(Structure structure) {
        structures.add(structure);
    }

    @Override
    public void removeStructure(Structure structure) {
        structures.remove(structure);
    }

    @Override
    public int numRoads() {
        return MAX_ROADS - roads.getPlayerRoads().size();
    }

    @Override
    public int numPosts() {
        int placed = (int) structures.stream()
                .filter(s -> s.getType() == Structure.Type.WATCH_TOWER)
                .count();
        return MAX_POSTS - placed;
    }

    @Override
    public int numLabs() {
        int placed = (int) structures.stream()
                .filter(s -> s.getType() == Structure.Type.LABORATORY)
                .count();
        return MAX_LABS - placed;
    }

    @Override
    public void addRoad(Edge road) {
        roads.add(road);
    }

    @Override
    public void addCard(DevelopmentCard card) {
        cards.add(card);
    }

    @Override
    public void removeCard(DevelopmentCard card) {
        cards.remove(card);
    }

    @Override
    public Map<ResourceType, Integer> getAllResources() {
        return Collections.unmodifiableMap(resources);
    }

    @Override
    public Collection<Structure> getStructures() {
        return Collections.unmodifiableCollection(structures);
    }

    @Override
    public Collection<Edge> getRoads() {
        return roads.getPlayerRoads();
    }

    @Override
    public Collection<DevelopmentCard> getCards() {
        return Collections.unmodifiableCollection(cards);
    }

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

    @Override
    public void addArmyCount() {
        armyCount++;
    }

    @Override
    public int getArmyCount() {
        return armyCount;
    }

    @Override
    public int getRoadLength() {
        return roads.getRoadLength(this);
    }

    @Override
    public boolean canBuildRoad() {
        return getResourceCount(ResourceType.WOOD) >= 1
                && getResourceCount(ResourceType.BRICK) >= 1;
    }

    @Override
    public boolean canBuildPost() {
        return getResourceCount(ResourceType.WOOD) >= 1
                && getResourceCount(ResourceType.BRICK) >= 1
                && getResourceCount(ResourceType.GRAIN) >= 1
                && getResourceCount(ResourceType.BANANA) >= 1;
    }

    @Override
    public boolean canBuildLab() {
        return getResourceCount(ResourceType.ORE) >= 3
                && getResourceCount(ResourceType.GRAIN) >= 2;
    }

    @Override
    public boolean canBuyDevelopmentCard() {
        return getResourceCount(ResourceType.ORE) >= 1
                && getResourceCount(ResourceType.GRAIN) >= 1
                && getResourceCount(ResourceType.BANANA) >= 1;
    }
}
