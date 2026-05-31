package org.bananarepublic.viewmodel;

import javafx.beans.property.*;
import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;
import org.bananarepublic.core.game.DevelopmentCard;

/**
 * Wraps a single Player from Core in observable properties for JavaFX binding.
 * Uses identical code path for dummy and real.
 */
public class PlayerViewModel {

    private final Player corePlayer;

    // Always visible to all
    private final StringProperty name;
    private final StringProperty colorId;
    private final IntegerProperty publicVp;
    private final IntegerProperty roadsBuilt;
    private final IntegerProperty postsBuilt;
    private final IntegerProperty labsBuilt;
    private final IntegerProperty resourceCount;
    private final IntegerProperty devCardCount;
    private final BooleanProperty hasLongestRoad = new SimpleBooleanProperty(false);
    private final BooleanProperty hasLargestArmy = new SimpleBooleanProperty(false);
    private final BooleanProperty isActive;

    // Only valid for "self" (active local player)
    private final IntegerProperty secretVp;

    public PlayerViewModel(Player player) {
        this.corePlayer = player;
        this.name = new SimpleStringProperty(player.getName());
        this.colorId = new SimpleStringProperty(player.getColor());
        this.publicVp = new SimpleIntegerProperty(player.getPublicVictoryPoints());
        this.secretVp = new SimpleIntegerProperty(player.getSecretVictoryPoints());
        this.resourceCount = new SimpleIntegerProperty(player.getNumResourceCards());
        this.devCardCount = new SimpleIntegerProperty(player.getNumDevelopmentCards());
        this.isActive = new SimpleBooleanProperty(player.isActive());

        // Compute built counts from Settings initial - remaining
        // Settings: INITIAL_ROADS=15, INITIAL_POSTS=5, INITIAL_LABS=4
        this.roadsBuilt = new SimpleIntegerProperty(
            org.bananarepublic.core.game.Settings.INITIAL_ROADS - player.numRoads()
        );
        this.postsBuilt = new SimpleIntegerProperty(
            org.bananarepublic.core.game.Settings.INITIAL_POSTS - player.numPosts()
        );
        this.labsBuilt = new SimpleIntegerProperty(
            org.bananarepublic.core.game.Settings.INITIAL_LABS - player.numLabs()
        );
    }

    /**
     * Called by GameViewModel.syncFromMediator() after each Action.
     * Re-reads all mutable state from the wrapped Core Player.
     */
    public void updateFromCore() {
        publicVp.set(corePlayer.getPublicVictoryPoints());
        secretVp.set(corePlayer.getSecretVictoryPoints());
        resourceCount.set(corePlayer.getNumResourceCards());
        devCardCount.set(corePlayer.getNumDevelopmentCards());
        isActive.set(corePlayer.isActive());
        roadsBuilt.set(org.bananarepublic.core.game.Settings.INITIAL_ROADS - corePlayer.numRoads());
        postsBuilt.set(org.bananarepublic.core.game.Settings.INITIAL_POSTS - corePlayer.numPosts());
        labsBuilt.set(org.bananarepublic.core.game.Settings.INITIAL_LABS - corePlayer.numLabs());
    }

    // Special card setters (called from GameViewModel with Mediator data)
    public void setHasLongestRoad(boolean v) { hasLongestRoad.set(v); }
    public void setHasLargestArmy(boolean v) { hasLargestArmy.set(v); }

    // Getters
    public int getPlayerId() { return corePlayer.getId(); }
    public Player getCorePlayer() { return corePlayer; }

    // Property accessors for binding
    public StringProperty nameProperty() { return name; }
    public StringProperty colorIdProperty() { return colorId; }
    public IntegerProperty publicVpProperty() { return publicVp; }
    public IntegerProperty secretVpProperty() { return secretVp; }
    public IntegerProperty roadsBuiltProperty() { return roadsBuilt; }
    public IntegerProperty postsBuiltProperty() { return postsBuilt; }
    public IntegerProperty labsBuiltProperty() { return labsBuilt; }
    public IntegerProperty resourceCountProperty() { return resourceCount; }
    public IntegerProperty devCardCountProperty() { return devCardCount; }
    public BooleanProperty hasLongestRoadProperty() { return hasLongestRoad; }
    public BooleanProperty hasLargestArmyProperty() { return hasLargestArmy; }
    public BooleanProperty isActiveProperty() { return isActive; }

    public int getTotalVp() {
        return corePlayer.getPublicVictoryPoints() + corePlayer.getSecretVictoryPoints();
    }
}
