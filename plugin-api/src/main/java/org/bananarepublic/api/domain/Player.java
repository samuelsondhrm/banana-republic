package org.bananarepublic.api.domain;

import java.util.Collection;
import java.util.Map;

import org.bananarepublic.api.board.Edge;

public interface Player {
    int getId();

    String getName();

    String getColor();

    boolean isActive();

    void setActive(boolean active);

    int getPublicPoints();

    int getSecretPoints();

    int getResourceCount(ResourceType type);

    int getTotalResourceCount();

    int getDevCardCount();

    void addResource(ResourceType type, int amount);

    void removeResource(ResourceType type, int amount);

    void addStructure(Structure structure);

    void removeStructure(Structure structure);

    int numRoads();

    int numPosts();

    int numLabs();

    void addRoad(Edge road);

    void addCard(DevelopmentCard card);

    void removeCard(DevelopmentCard card);

    Map<ResourceType, Integer> getAllResources();

    Collection<Structure> getStructures();

    Collection<Edge> getRoads();

    Collection<DevelopmentCard> getCards();

    void addArmyCount();

    int getArmyCount();

    int getRoadLength();

    boolean canBuildRoad();

    boolean canBuildPost();

    boolean canBuildLab();

    boolean canBuyDevelopmentCard();
}
