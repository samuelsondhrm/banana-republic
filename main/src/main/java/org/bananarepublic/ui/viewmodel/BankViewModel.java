package org.bananarepublic.ui.viewmodel;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import org.bananarepublic.api.domain.ResourceType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Observable wrapper for Bank resource counts.
 * Updated via event-driven flow (onBankChanged / syncFromMediator),
 * seeded once from FiniteBank cast in GameViewModel constructor.
 */
public class BankViewModel {

    private final Map<ResourceType, IntegerProperty> counts = new EnumMap<>(ResourceType.class);

    public BankViewModel() {
        for (ResourceType r : ResourceType.values()) {
            counts.put(r, new SimpleIntegerProperty(19)); // default supply
        }
    }

    public void setCount(ResourceType type, int count) {
        counts.get(type).set(count);
    }

    public int getCount(ResourceType type) {
        return counts.get(type).get();
    }

    public IntegerProperty woodCountProperty() {
        return counts.get(ResourceType.WOOD);
    }

    public IntegerProperty brickCountProperty() {
        return counts.get(ResourceType.BRICK);
    }

    public IntegerProperty wheatCountProperty() {
        return counts.get(ResourceType.GRAIN);
    }

    public IntegerProperty oreCountProperty() {
        return counts.get(ResourceType.ORE);
    }

    public IntegerProperty bananaCountProperty() {
        return counts.get(ResourceType.BANANA);
    }

    public IntegerProperty countProperty(ResourceType type) {
        return counts.get(type);
    }
}
