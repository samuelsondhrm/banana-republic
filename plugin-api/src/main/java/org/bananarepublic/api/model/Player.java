package org.bananarepublic.api.model;

public interface Player {
    String getName();
    int getResourceCount(ResourceType type);
    void addResource(ResourceType type, int amount);
    void removeResource(ResourceType type, int amount);
}
