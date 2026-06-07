package org.bananarepublic.ui.viewmodel;

import javafx.beans.property.*;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;

/**
 * Wraps a Player from Core in observable properties for JavaFX binding.
 */
public class PlayerViewModel {

    /**
     * The core player.
     */
    private final Player corePlayer;
    // private final PlayerStrategy botStrategy;
    /**
     * The name.
     */
    private final StringProperty name;
    /**
     * The color id.
     */
    private final StringProperty colorId;
    /**
     * The public vp.
     */
    private final IntegerProperty publicVp;
    /**
     * The secret vp.
     */
    private final IntegerProperty secretVp;
    /**
     * The roads placed.
     */
    private final IntegerProperty roadsPlaced;
    /**
     * The posts placed.
     */
    private final IntegerProperty postsPlaced;
    /**
     * The labs placed.
     */
    private final IntegerProperty labsPlaced;
    /**
     * The resource count.
     */
    private final IntegerProperty resourceCount;
    /**
     * The dev card count.
     */
    private final IntegerProperty devCardCount;
    /**
     * Flag indicating whether longest road.
     */
    private final BooleanProperty hasLongestRoad = new SimpleBooleanProperty(false);
    /**
     * Flag indicating whether largest army.
     */
    private final BooleanProperty hasLargestArmy = new SimpleBooleanProperty(false);
    /**
     * Flag indicating whether active.
     */
    private final BooleanProperty isActive;

    /**
     * Constructs a new PlayerViewModel.
     *
     * @param player the player
     */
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

    /**
     * Gets the resource count.
     *
     * @param type the type
     * @return the get resource count value
     */
    public int getResourceCount(ResourceType type) {
        return corePlayer.getResourceCount(type);
    }

    /**
     * Sets the has longest road.
     *
     * @param v the v
     */
    public void setHasLongestRoad(boolean v) {
        hasLongestRoad.set(v);
    }

    /**
     * Sets the has largest army.
     *
     * @param v the v
     */
    public void setHasLargestArmy(boolean v) {
        hasLargestArmy.set(v);
    }

    /**
     * Gets the player id.
     *
     * @return the get player id value
     */
    public int getPlayerId() {
        return corePlayer.getId();
    }

    /**
     * Gets the core player.
     *
     * @return the get core player value
     */
    public Player getCorePlayer() {
        return corePlayer;
    }

    /**
     * Name property.
     *
     * @return the name property value
     */
    public StringProperty nameProperty() {
        return name;
    }

    /**
     * Color id property.
     *
     * @return the color id property value
     */
    public StringProperty colorIdProperty() {
        return colorId;
    }

    /**
     * Public vp property.
     *
     * @return the public vp property value
     */
    public IntegerProperty publicVpProperty() {
        return publicVp;
    }

    /**
     * Secret vp property.
     *
     * @return the secret vp property value
     */
    public IntegerProperty secretVpProperty() {
        return secretVp;
    }

    /**
     * Roads placed property.
     *
     * @return the roads placed property value
     */
    public IntegerProperty roadsPlacedProperty() {
        return roadsPlaced;
    }

    /**
     * Posts placed property.
     *
     * @return the posts placed property value
     */
    public IntegerProperty postsPlacedProperty() {
        return postsPlaced;
    }

    /**
     * Labs placed property.
     *
     * @return the labs placed property value
     */
    public IntegerProperty labsPlacedProperty() {
        return labsPlaced;
    }

    /**
     * Resource count property.
     *
     * @return the resource count property value
     */
    public IntegerProperty resourceCountProperty() {
        return resourceCount;
    }

    /**
     * Dev card count property.
     *
     * @return the dev card count property value
     */
    public IntegerProperty devCardCountProperty() {
        return devCardCount;
    }

    /**
     * Checks if the longest road property.
     *
     * @return the has longest road property value
     */
    public BooleanProperty hasLongestRoadProperty() {
        return hasLongestRoad;
    }

    /**
     * Checks if the largest army property.
     *
     * @return the has largest army property value
     */
    public BooleanProperty hasLargestArmyProperty() {
        return hasLargestArmy;
    }

    /**
     * Checks if the active property.
     *
     * @return the is active property value
     */
    public BooleanProperty isActiveProperty() {
        return isActive;
    }

    /**
     * Gets the total vp.
     *
     * @return the get total vp value
     */
    public int getTotalVp() {
        return corePlayer.getPublicPoints() + corePlayer.getSecretPoints();
    }
}
