package org.bananarepublic.viewmodel;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import org.bananarepublic.core.game.ResourceType;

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

    // Property accessors for binding
    public IntegerProperty woodCountProperty()   { return counts.get(ResourceType.KAYU); }
    public IntegerProperty brickCountProperty()  { return counts.get(ResourceType.BATU_BATA); }
    public IntegerProperty wheatCountProperty()  { return counts.get(ResourceType.GANDUM); }
    public IntegerProperty oreCountProperty()    { return counts.get(ResourceType.BIJIH); }
    public IntegerProperty bananaCountProperty() { return counts.get(ResourceType.PISANG); }

    public IntegerProperty countProperty(ResourceType type) {
        return counts.get(type);
    }
}
