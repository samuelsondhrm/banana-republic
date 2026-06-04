package org.bananarepublic.viewmodel;

import javafx.beans.property.*;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.PlayerStrategy;
import org.bananarepublic.api.model.ResourceType;

/**
 * Wraps a Player from Core in observable properties for JavaFX binding.
 */
public class PlayerViewModel {

    private final Player corePlayer;
    // private final PlayerStrategy botStrategy;
    private final StringProperty name;
    private final StringProperty colorId;
    private final IntegerProperty publicVp;
    private final IntegerProperty secretVp;
    private final IntegerProperty roadsPlaced;
    private final IntegerProperty postsPlaced;
    private final IntegerProperty labsPlaced;
    private final IntegerProperty resourceCount;
    private final IntegerProperty devCardCount;
    private final BooleanProperty hasLongestRoad = new SimpleBooleanProperty(false);
    private final BooleanProperty hasLargestArmy = new SimpleBooleanProperty(false);
    private final BooleanProperty isActive;

    public PlayerViewModel(Player player) {
        this.corePlayer = player;
        this.name = new SimpleStringProperty(player.getName());
        this.colorId = new SimpleStringProperty(player.getColor());
        this.publicVp = new SimpleIntegerProperty(player.getPublicPoints());
        this.secretVp = new SimpleIntegerProperty(player.getSecretPoints());
        this.resourceCount = new SimpleIntegerProperty(player.getTotalResourceCount());
        this.devCardCount = new SimpleIntegerProperty(player.getDevCardCount());
        this.isActive = new SimpleBooleanProperty(player.isActive());
        this.roadsPlaced = new SimpleIntegerProperty(15 - player.numRoads());
        this.postsPlaced = new SimpleIntegerProperty(5 - player.numPosts());
        this.labsPlaced = new SimpleIntegerProperty(4 - player.numLabs());
    }

    /**
     * Re-reads all mutable state from the wrapped Core Player.
     * Called by GameViewModel after each action.
     */
    public void updateFromCore() {
        publicVp.set(corePlayer.getPublicPoints());
        secretVp.set(corePlayer.getSecretPoints());
        resourceCount.set(corePlayer.getTotalResourceCount());
        devCardCount.set(corePlayer.getDevCardCount());
        isActive.set(corePlayer.isActive());
        roadsPlaced.set(15 - corePlayer.numRoads());
        postsPlaced.set(5 - corePlayer.numPosts());
        labsPlaced.set(4 - corePlayer.numLabs());
    }

    public int getResourceCount(ResourceType type) {
        return corePlayer.getResourceCount(type);
    }

    public void setHasLongestRoad(boolean v) {
        hasLongestRoad.set(v);
    }

    public void setHasLargestArmy(boolean v) {
        hasLargestArmy.set(v);
    }

    public int getPlayerId() {
        return corePlayer.getId();
    }

    public Player getCorePlayer() {
        return corePlayer;
    }

    public StringProperty nameProperty() {
        return name;
    }

    public StringProperty colorIdProperty() {
        return colorId;
    }

    public IntegerProperty publicVpProperty() {
        return publicVp;
    }

    public IntegerProperty secretVpProperty() {
        return secretVp;
    }

    public IntegerProperty roadsPlacedProperty() {
        return roadsPlaced;
    }

    public IntegerProperty postsPlacedProperty() {
        return postsPlaced;
    }

    public IntegerProperty labsPlacedProperty() {
        return labsPlaced;
    }

    public IntegerProperty resourceCountProperty() {
        return resourceCount;
    }

    public IntegerProperty devCardCountProperty() {
        return devCardCount;
    }

    public BooleanProperty hasLongestRoadProperty() {
        return hasLongestRoad;
    }

    public BooleanProperty hasLargestArmyProperty() {
        return hasLargestArmy;
    }

    public BooleanProperty isActiveProperty() {
        return isActive;
    }


    public int getTotalVp() {
        return corePlayer.getSecretPoints();
    }
}
