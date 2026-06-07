package org.bananarepublic.api.domain;

import java.util.Collection;
import java.util.Map;

import org.bananarepublic.api.board.Edge;

/**
 * Player represents the Player interface.
 */
public interface Player {
    /**
     * Gets the id.
     *
     * @return the get id value
     */
    int getId();

    /**
     * Gets the name.
     *
     * @return the get name value
     */
    String getName();

    /**
     * Gets the color.
     *
     * @return the get color value
     */
    String getColor();

    /**
     * Checks if the active.
     *
     * @return the is active value
     */
    boolean isActive();

    /**
     * Sets the active.
     *
     * @param active the active
     */
    void setActive(boolean active);

    /**
     * Gets the public points.
     *
     * @return the get public points value
     */
    int getPublicPoints();

    /**
     * Gets the secret points.
     *
     * @return the get secret points value
     */
    int getSecretPoints();

    /**
     * Gets the resource count.
     *
     * @param type the type
     * @return the get resource count value
     */
    int getResourceCount(ResourceType type);

    /**
     * Gets the total resource count.
     *
     * @return the get total resource count value
     */
    int getTotalResourceCount();

    /**
     * Gets the dev card count.
     *
     * @return the get dev card count value
     */
    int getDevCardCount();

    /**
     * Add resource.
     *
     * @param type the type
     * @param amount the amount
     */
    void addResource(ResourceType type, int amount);

    /**
     * Remove resource.
     *
     * @param type the type
     * @param amount the amount
     */
    void removeResource(ResourceType type, int amount);

    /**
     * Add structure.
     *
     * @param structure the structure
     */
    void addStructure(Structure structure);

    /**
     * Remove structure.
     *
     * @param structure the structure
     */
    void removeStructure(Structure structure);

    /**
     * Num roads.
     *
     * @return the num roads value
     */
    int numRoads();

    /**
     * Num posts.
     *
     * @return the num posts value
     */
    int numPosts();

    /**
     * Num labs.
     *
     * @return the num labs value
     */
    int numLabs();

    /**
     * Add road.
     *
     * @param road the road
     */
    void addRoad(Edge road);

    /**
     * Add card.
     *
     * @param card the card
     */
    void addCard(DevelopmentCard card);

    /**
     * Remove card.
     *
     * @param card the card
     */
    void removeCard(DevelopmentCard card);

    /**
     * Gets the all resources.
     *
     * @return the get all resources value
     */
    Map<ResourceType, Integer> getAllResources();

    /**
     * Gets the structures.
     *
     * @return the get structures value
     */
    Collection<Structure> getStructures();

    /**
     * Gets the roads.
     *
     * @return the get roads value
     */
    Collection<Edge> getRoads();

    /**
     * Gets the cards.
     *
     * @return the get cards value
     */
    Collection<DevelopmentCard> getCards();

    /**
     * Add army count.
     */
    void addArmyCount();

    /**
     * Gets the army count.
     *
     * @return the get army count value
     */
    int getArmyCount();

    /**
     * Gets the road length.
     *
     * @return the get road length value
     */
    int getRoadLength();

    /**
     * Can build road.
     *
     * @return the can build road value
     */
    boolean canBuildRoad();

    /**
     * Can build post.
     *
     * @return the can build post value
     */
    boolean canBuildPost();

    /**
     * Can build lab.
     *
     * @return the can build lab value
     */
    boolean canBuildLab();

    /**
     * Can buy development card.
     *
     * @return the can buy development card value
     */
    boolean canBuyDevelopmentCard();
}
