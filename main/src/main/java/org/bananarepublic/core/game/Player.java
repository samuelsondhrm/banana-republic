package org.bananarepublic.core.game;

import java.util.Map;

/**
 * Interface representing a player in the game.
 * Implemented by HumanPlayer and can be extended by bot players.
 */
public interface Player {

    int numRoads();

    int numPosts();

    int numLabs();

    void buildRoad();

    void buildPost();

    void buildLab();

    void buyDevelopmentCard();

    void useRoad();

    void usePost();

    void useLab();

    void playDevelopmentCard(DevelopmentCard card);

    Map<DevelopmentCard, Integer> getDevCards();

    void addResource(ResourceType type, int amount, Bank bank);

    /**
     * Adds a resource of a given type and amount to the player's inventory
     * 
     * @param type   the resource type to add
     * @param amount the quantity to add
     */
    void addResource(ResourceType type, int amount);

    /**
     * Gets the quantity of a specific resource type
     * 
     * @param type the resource type to query
     * @return the quantity of the resource, or 0 if not present
     */
    int getResources(ResourceType type);

    /**
     * Gets the total number of all resources the player has
     * 
     * @return sum of all resource quantities
     */
    int getTotalResources();

    void removeResource(ResourceType resource);

    void removeResource(ResourceType resource, int amount);

    // void removeResource(ResourceType resource, int amount, Bank bank);

    int getNumResourceCards();

    int getNumDevelopmentCards();

    void addDevelopmentCard(DevelopmentCard card);

    Player getImmutableCopy();

    String getName();

    int getId();

    int numPlayedKnights();

    int numVictoryPoints();

    int getPublicVictoryPoints();

    int getSecretVictoryPoints();

    String getColor();

    boolean canBuyDevelopmentCard();

    boolean canBuildRoad();

    boolean canBuildLab();

    boolean canBuildPost();

    boolean hasResource(ResourceType resource, int amount);

    boolean isActive();

    void setActive(boolean b);

}