package org.bananarepublic.api.engine;

/**
 * GameEngineView represents the Game engine view interface.
 */
public interface GameEngineView extends GameView {
    /**
     * Checks if the pending setup road.
     *
     * @return the has pending setup road value
     */
    boolean hasPendingSetupRoad();
}
