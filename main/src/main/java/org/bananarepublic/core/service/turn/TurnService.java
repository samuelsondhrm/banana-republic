package org.bananarepublic.core.service.turn;

import java.util.Optional;

import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.support.Response;

/**
 * TurnService represents the Turn service interface.
 */
public interface TurnService {
    /**
     * Gets the current player.
     *
     * @return the get current player value
     */
    Player getCurrentPlayer();

    /**
     * Gets the current player index.
     *
     * @return the get current player index value
     */
    int getCurrentPlayerIndex();

    /**
     * Gets the turn counter.
     *
     * @return the get turn counter value
     */
    int getTurnCounter();

    /**
     * Checks if the setup phase.
     *
     * @return the is setup phase value
     */
    boolean isSetupPhase();

    /**
     * Checks if the game over.
     *
     * @return the is game over value
     */
    boolean isGameOver();

    /**
     * Gets the winner.
     *
     * @return the get winner value
     */
    Optional<Player> getWinner();

    /**
     * End turn.
     *
     * @return the end turn value
     */
    Response<Void> endTurn();

    /**
     * Check status.
     *
     * @return the check status value
     */
    Response<Player> checkStatus();
}
