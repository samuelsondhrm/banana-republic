package org.bananarepublic.api.domain;

import java.util.Map;

public interface Bank {
    boolean hasResource(ResourceType type, int amount);

    void takeResource(ResourceType type, int amount);

    void returnResource(ResourceType type, int amount);

    int getResourceCount(ResourceType type);

    Map<ResourceType, Integer> getAvailableResources();

    int getTradeRatio(Player player, ResourceType offered);
}
