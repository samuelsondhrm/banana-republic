package org.bananarepublic.core.game;

import org.bananarepublic.core.event.GameEventPublisher;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * HumanPlayer represents a human-controlled player in the game
 */
public class HumanPlayer implements Player {
    private final String name;
    private final int id;

    private final Map<ResourceType, Integer> resources;
    private final Map<DevelopmentCard, Integer> devCards;

    private int numRoads;
    private int numPosts;
    private int numLabs;

    private int numPlayedKnights;
    private final String colorId;
    private int numPublicVictoryPoints = 0;   // dari bangunan + special cards
    private int numSecretVictoryPoints = 0;   // dari kartu PRESTASI saja

    private boolean isActive = false;

    public HumanPlayer(String name, int id, String colorId) {
        this.name = name;
        this.colorId = colorId;
        this.id = id;
        this.numRoads = Settings.INITIAL_ROADS;
        this.numLabs = Settings.INITIAL_LABS;
        this.numPosts = Settings.INITIAL_POSTS;
        this.numPublicVictoryPoints = 0;
        this.numSecretVictoryPoints = 0;
        // initialize resources
        this.resources = new HashMap<>();
        for (ResourceType r : ResourceType.values()) {
            resources.put(r, Settings.INITIAL_RESOURCES);
        }
        // initial devcards hand (deck)
        this.devCards = new HashMap<>();
        for (DevelopmentCard card : DevelopmentCard.values()) {
            devCards.put(card, 0);
        }
    }

    @Override
    public String getColor() {
        return this.colorId;
    }

    @Override
    public int numRoads() {
        return numRoads;
    }

    @Override
    public int numPosts() {
        return numPosts;
    }

    @Override
    public int numLabs() {
        return numLabs;
    }

    @Override
    public void buildRoad() {
        for (Map.Entry<ResourceType, Integer> price : Settings.ROAD_COST.entrySet()) {
            removeResource(price.getKey(), price.getValue());
        }
    }

    @Override
    public boolean canBuildRoad() {
        for (Map.Entry<ResourceType, Integer> price : Settings.ROAD_COST.entrySet()) {
            double result = resources.get(price.getKey()) - price.getValue();
            if (result < 0) {
                return false;
            }
        }
        if (numRoads > 0) {
            return true;
        }
        return false;
    }

    @Override
    public void buildPost() {
        for (Map.Entry<ResourceType, Integer> price : Settings.POST_COST.entrySet()) {
            removeResource(price.getKey(), price.getValue());
        }
    }

    @Override
    public boolean canBuildPost() {
        for (Map.Entry<ResourceType, Integer> price : Settings.POST_COST.entrySet()) {
            double result = resources.get(price.getKey()) - price.getValue();
            if (result < 0) {
                return false;
            }
        }
        if (numPosts > 0) {
            return true;
        }
        return false;
    }

    @Override
    public void buildLab() {
        for (Map.Entry<ResourceType, Integer> price : Settings.LAB_COST.entrySet()) {
            removeResource(price.getKey(), price.getValue());
        }
    }

    @Override
    public boolean canBuildLab() {
        for (Map.Entry<ResourceType, Integer> price : Settings.LAB_COST.entrySet()) {
            double result = resources.get(price.getKey()) - price.getValue();
            if (result < 0) {
                return false;
            }
        }
        if (numLabs > 0) {
            return true;
        }
        return false;
    }

    @Override
    public void buyDevelopmentCard() {
        for (Map.Entry<ResourceType, Integer> price : Settings.DEV_COST.entrySet()) {
            removeResource(price.getKey(), price.getValue());
        }
    }

    @Override
    public boolean canBuyDevelopmentCard() {
        for (Map.Entry<ResourceType, Integer> price : Settings.DEV_COST.entrySet()) {
            double result = resources.get(price.getKey()) - price.getValue();
            if (result < 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void addResource(ResourceType type, int amount) {
        resources.merge(type, amount, Integer::sum);
        org.bananarepublic.core.event.GameEventPublisher.getInstance().publishResourceChanged(this, type,
                getResources(type));
    }

    @Override
    public void addResource(ResourceType type, int amount, Bank bank) {
        bank.getResource(type, amount);
        addResource(type, amount);
    }

    @Override
    public int getResources(ResourceType type) {
        return resources.getOrDefault(type, 0);
    }

    @Override
    public int getTotalResources() {
        return resources.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public void useRoad() {
        assert numRoads > 0;
        numRoads--;
    }

    @Override
    public void useLab() {
        assert numLabs > 0;
        numLabs--;
        numPosts++;
        numPublicVictoryPoints++;
    }

    @Override
    public void usePost() {
        assert numPosts > 0;
        numPosts--;
        numPublicVictoryPoints++;
    }

    @Override
    public int numPlayedKnights() {
        return numPlayedKnights;
    }

    @Override
    public void playDevelopmentCard(DevelopmentCard card) {
        int numCards = devCards.get(card);
        if (numCards > 0) {
            if (card == DevelopmentCard.PENJAGA) {
                numPlayedKnights++;
            }
            devCards.put(card, --numCards);
        } else {
            String message = String.format(
                    "The player doesn't have the development card %s", card.toString());
            throw new IllegalArgumentException(message);
        }
    }

    @Override
    public void addDevelopmentCard(DevelopmentCard card) {
        if (card == DevelopmentCard.PRESTASI) {
            numSecretVictoryPoints++;
        }
        int newVal = devCards.get(card) + 1;
        devCards.put(card, newVal);
    }

   @Override
    public int getNumResourceCards(){
        int count = 0;
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            count += entry.getValue();
        }
        return count;
    }

    @Override
    public int getNumDevelopmentCards() {
        int count = 0;
        for (Map.Entry<DevelopmentCard, Integer> entry : devCards.entrySet()) {
            count += entry.getValue();
        }
        return count;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public int numVictoryPoints(){
        return numPublicVictoryPoints + numSecretVictoryPoints;
    }

    @Override
    public int getPublicVictoryPoints(){
        return numPublicVictoryPoints;
    }

    @Override
    public int getSecretVictoryPoints(){
        return numSecretVictoryPoints;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof Player)) {
            return false;
        }
        Player other = (Player) obj;
        if (id != other.getId()) {
            return false;
        }
        return true;
    }

    @Override
    public Map<DevelopmentCard, Integer> getDevCards() {
        return Collections.unmodifiableMap(devCards);
    }

    @Override
    public void removeResource(ResourceType resource) {
        removeResource(resource, 1);
    }

    @Override
    public void removeResource(ResourceType resource, int amount) {
        int current = resources.getOrDefault(resource, 0);
        resources.put(resource, Math.max(0, current - amount));
        GameEventPublisher.getInstance().publishResourceChanged(this, resource,
                getResources(resource));
    }

    /**
     * Needs to change, ImmutablePlayer has not been implemented
     * 
     * @return
     */
    @Override
    public Player getImmutableCopy() {
        return this;
    }

    @Override
    public boolean hasResource(ResourceType resource, int amount) {
        return resources.getOrDefault(resource, 0) >= amount;
    }

    @Override
    public boolean isActive() {
        return isActive;
    }

    @Override
    public void setActive(boolean b) {
        isActive = b;
    }
}