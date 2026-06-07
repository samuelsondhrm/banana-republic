package org.bananarepublic.api.domain;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

public class TradeOffer {
    private final Map<ResourceType, Integer> offer;
    private final Map<ResourceType, Integer> request;

    public TradeOffer() {
        this.offer = new HashMap<>();
        this.request = new HashMap<>();
    }

    public TradeOffer(Map<ResourceType, Integer> offerred, Map<ResourceType, Integer> requested) {
        this.offer = new HashMap<>(offerred);
        this.request = new HashMap<>(requested);
    }

    public Map<ResourceType, Integer> getOffer() {
        return Collections.unmodifiableMap(offer);
    }

    public Map<ResourceType, Integer> getRequest() {
        return Collections.unmodifiableMap(request);
    }

    public void addOffer(ResourceType type) {
        addOffer(type, 1);
    }

    public void addOffer(ResourceType type, int amount) {
        offer.put(type, offer.getOrDefault(type, 0) + amount);
    }

    public void addRequest(ResourceType type) {
        addRequest(type, 1);
    }

    public void addRequest(ResourceType type, int amount) {
        request.put(type, request.getOrDefault(type, 0) + amount);
    }

    public void removeOffer(ResourceType type) {
        removeOffer(type, 1);
    }

    public void removeOffer(ResourceType type, int amount) {
        offer.put(type, offer.getOrDefault(type, 0) - amount);
        if (offer.get(type) <= 0) {
            offer.remove(type);
        }
    }

    public void removeRequest(ResourceType type) {
        removeRequest(type, 1);
    }

    public void removeRequest(ResourceType type, int amount) {
        request.put(type, request.getOrDefault(type, 0) - amount);
        if (request.get(type) <= 0) {
            request.remove(type);
        }
    }
}