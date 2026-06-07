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

    /**
     * Constructs a new BankViewModel.
     */
    public BankViewModel() {
        for (ResourceType r : ResourceType.values()) {
            counts.put(r, new SimpleIntegerProperty(19)); // default supply
        }
    }

    /**
     * Sets the count.
     *
     * @param type the type
     * @param count the count
     */
    public void setCount(ResourceType type, int count) {
        counts.get(type).set(count);
    }

    /**
     * Gets the count.
     *
     * @param type the type
     * @return the get count value
     */
    public int getCount(ResourceType type) {
        return counts.get(type).get();
    }

    /**
     * Wood count property.
     *
     * @return the wood count property value
     */
    public IntegerProperty woodCountProperty() {
        return counts.get(ResourceType.WOOD);
    }

    /**
     * Brick count property.
     *
     * @return the brick count property value
     */
    public IntegerProperty brickCountProperty() {
        return counts.get(ResourceType.BRICK);
    }

    /**
     * Wheat count property.
     *
     * @return the wheat count property value
     */
    public IntegerProperty wheatCountProperty() {
        return counts.get(ResourceType.GRAIN);
    }

    /**
     * Ore count property.
     *
     * @return the ore count property value
     */
    public IntegerProperty oreCountProperty() {
        return counts.get(ResourceType.ORE);
    }

    /**
     * Banana count property.
     *
     * @return the banana count property value
     */
    public IntegerProperty bananaCountProperty() {
        return counts.get(ResourceType.BANANA);
    }

    /**
     * Count property.
     *
     * @param type the type
     * @return the count property value
     */
    public IntegerProperty countProperty(ResourceType type) {
        return counts.get(type);
    }
}
