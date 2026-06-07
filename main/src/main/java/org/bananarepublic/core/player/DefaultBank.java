package org.bananarepublic.core.player;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;

public class DefaultBank implements Bank {
    private Map<ResourceType, Integer> supply;
    private int bankRate = 4;

    public DefaultBank() {
        this.supply = new HashMap<>();
        supply.put(ResourceType.BRICK, 19);
        supply.put(ResourceType.WOOD, 19);
        supply.put(ResourceType.ORE, 19);
        supply.put(ResourceType.GRAIN, 19);
        supply.put(ResourceType.BANANA, 19);
    }

    @Override
    public boolean hasResource(ResourceType type, int amount) {
        return supply.getOrDefault(type, 0) >= amount;
    }

    @Override
    public void takeResource(ResourceType type, int amount) {
        if (!hasResource(type, amount)) {
            throw new IllegalStateException("Not enough resources available at the moment");
        }
        supply.put(type, supply.get(type) - amount);
    }

    @Override
    public void returnResource(ResourceType type, int amount) {
        supply.put(type, supply.getOrDefault(type, 0) + amount);
    }

    public int getAvailableSupply(ResourceType type) {
        return supply.getOrDefault(type, 0);
    }

    /**
     * Replaces bank supply (used when restoring a saved game).
     *
     * @param newSupply resource counts keyed by type
     */
    public void replaceSupply(Map<ResourceType, Integer> newSupply) {
        supply.clear();
        for (ResourceType type : ResourceType.values()) {
            supply.put(type, newSupply.getOrDefault(type, 0));
        }
    }

    @Override
    public int getResourceCount(ResourceType type) {
        return supply.getOrDefault(type, 0);
    }

    @Override
    public Map<ResourceType, Integer> getAvailableResources() {
        return Collections.unmodifiableMap(supply);
    }

    @Override
    public int getTradeRatio(Player player, ResourceType offered) {
        // Check for harbor trade ratio first
        int harborRatio = player.getStructures().stream()
                .filter(structure -> structure.getHarbor() != null
                        && structure.getHarbor().getTradeRatio(offered) < bankRate)
                .mapToInt(structure -> structure.getHarbor().getTradeRatio(offered))
                .min()
                .orElse(bankRate);

        return harborRatio;
    }

}
