package org.bananarepublic.api.domain;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

/**
 * TradeOffer represents the Trade offer class.
 */
public class TradeOffer {
    /**
     * The offer.
     */
    private final Map<ResourceType, Integer> offer;
    /**
     * The request.
     */
    private final Map<ResourceType, Integer> request;

    /**
     * Constructs a new TradeOffer.
     */
    public TradeOffer() {
        this.offer = new HashMap<>();
        this.request = new HashMap<>();
    }

    /**
     * Constructs a new TradeOffer.
     *
     * @param offerred the offerred
     * @param requested the requested
     */
    public TradeOffer(Map<ResourceType, Integer> offerred, Map<ResourceType, Integer> requested) {
        this.offer = new HashMap<>(offerred);
        this.request = new HashMap<>(requested);
    }

    /**
     * Gets the offer.
     *
     * @return the get offer value
     */
    public Map<ResourceType, Integer> getOffer() {
        return Collections.unmodifiableMap(offer);
    }

    /**
     * Gets the request.
     *
     * @return the get request value
     */
    public Map<ResourceType, Integer> getRequest() {
        return Collections.unmodifiableMap(request);
    }

    /**
     * Add offer.
     *
     * @param type the type
     */
    public void addOffer(ResourceType type) {
        addOffer(type, 1);
    }

    /**
     * Add offer.
     *
     * @param type the type
     * @param amount the amount
     */
    public void addOffer(ResourceType type, int amount) {
        offer.put(type, offer.getOrDefault(type, 0) + amount);
    }

    /**
     * Add request.
     *
     * @param type the type
     */
    public void addRequest(ResourceType type) {
        addRequest(type, 1);
    }

    /**
     * Add request.
     *
     * @param type the type
     * @param amount the amount
     */
    public void addRequest(ResourceType type, int amount) {
        request.put(type, request.getOrDefault(type, 0) + amount);
    }

    /**
     * Remove offer.
     *
     * @param type the type
     */
    public void removeOffer(ResourceType type) {
        removeOffer(type, 1);
    }

    /**
     * Remove offer.
     *
     * @param type the type
     * @param amount the amount
     */
    public void removeOffer(ResourceType type, int amount) {
        offer.put(type, offer.getOrDefault(type, 0) - amount);
        if (offer.get(type) <= 0) {
            offer.remove(type);
        }
    }

    /**
     * Remove request.
     *
     * @param type the type
     */
    public void removeRequest(ResourceType type) {
        removeRequest(type, 1);
    }

    /**
     * Remove request.
     *
     * @param type the type
     * @param amount the amount
     */
    public void removeRequest(ResourceType type, int amount) {
        request.put(type, request.getOrDefault(type, 0) - amount);
        if (request.get(type) <= 0) {
            request.remove(type);
        }
    }
}