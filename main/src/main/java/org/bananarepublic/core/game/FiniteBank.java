package org.bananarepublic.core.game;

import java.util.HashMap;
import java.util.Map;

public class FiniteBank implements Bank {
    Map<ResourceType, Integer> supply;
    int bankRate = 4;
    double portRate;

    public FiniteBank() {
        this.supply = new HashMap<>();
        supply.put(ResourceType.BATU_BATA, 19);
        supply.put(ResourceType.KAYU, 19);
        supply.put(ResourceType.BIJIH, 19);
        supply.put(ResourceType.GANDUM, 19);
        supply.put(ResourceType.PISANG, 19);
    }

    @Override
    public void getResource(ResourceType resource, int count) {
        if (count < 0) {
            throw new IllegalArgumentException("count must be more than  0");
        }
        int currentAmount = supply.get(resource);
        if (currentAmount >= count) {
            supply.put(resource, currentAmount - count);
        } else {
            // implement after exception handler exists
            throw new IllegalStateException("bank is out of that resource");
        }
    }

    @Override
    public void discardResource(ResourceType resource, int count) {
        if (count < 0) {
            throw new IllegalArgumentException("count must be more than 0");
        }
        int currentAmount = supply.get(resource);
        int newAmount = Math.min(19, currentAmount + count);
        supply.put(resource, newAmount);
    }

    @Override
    public int getBankRate() {
        return bankRate;
    }

    public int getAvailableSupply(ResourceType resource) {
        return supply.get(resource);
    }

}
