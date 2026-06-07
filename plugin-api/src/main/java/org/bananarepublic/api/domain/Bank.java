package org.bananarepublic.api.domain;

import java.util.Map;

/**
 * Bank represents the Bank interface.
 */
public interface Bank {
    /**
     * Checks if the resource.
     *
     * @param type the type
     * @param amount the amount
     * @return the has resource value
     */
    boolean hasResource(ResourceType type, int amount);

    /**
     * Take resource.
     *
     * @param type the type
     * @param amount the amount
     */
    void takeResource(ResourceType type, int amount);

    /**
     * Return resource.
     *
     * @param type the type
     * @param amount the amount
     */
    void returnResource(ResourceType type, int amount);

    /**
     * Gets the resource count.
     *
     * @param type the type
     * @return the get resource count value
     */
    int getResourceCount(ResourceType type);

    /**
     * Gets the available resources.
     *
     * @return the get available resources value
     */
    Map<ResourceType, Integer> getAvailableResources();

    /**
     * Gets the trade ratio.
     *
     * @param player the player
     * @param offered the offered
     * @return the get trade ratio value
     */
    int getTradeRatio(Player player, ResourceType offered);
}
