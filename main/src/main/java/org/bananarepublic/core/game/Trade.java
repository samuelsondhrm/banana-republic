package org.bananarepublic.core.game;

import java.util.HashMap;
import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.Collections;


public class Trade {
    private final int traderId;
    private final Map<ResourceType, Integer> offering;
    private final Map<ResourceType, Integer> requesting;

    private final Set<Integer> acceptedPlayers;
    private final Set<Integer> declinedPlayers;

    public Trade(int traderId, Map<ResourceType, Integer> offering, Map<ResourceType, Integer> requesting) {
        this.traderId = traderId;

        this.offering = new HashMap<>(offering);
        this.requesting = new HashMap<>(requesting);

        this.acceptedPlayers = new HashSet<>();
        this.declinedPlayers = new HashSet<>();
    }

    public void accept(int playerId) {
        acceptedPlayers.add(playerId);
    }

    public void decline(int playerId) {
        declinedPlayers.add(playerId);
    }

    public int getTraderId() {
        return traderId;
    }

    public Set<Integer> getAcceptedPlayers() {
        return Collections.unmodifiableSet(acceptedPlayers);
    }

    public Set<Integer> getDeclinedPlayers() {
        return Collections.unmodifiableSet(declinedPlayers);
    }

    public Map<ResourceType, Integer> getOffering() {
        return Collections.unmodifiableMap(offering);
    }

    public Map<ResourceType, Integer> getRequesting() {
        return Collections.unmodifiableMap(requesting);
    }
}