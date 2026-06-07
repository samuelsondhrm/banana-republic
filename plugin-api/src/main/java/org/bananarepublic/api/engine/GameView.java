package org.bananarepublic.api.engine;

import java.util.List;
import java.util.Optional;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.domain.Player;

/**
 * GameView represents the Game view interface.
 */
public interface GameView {
    /**
     * Gets the all players.
     *
     * @return the get all players value
     */
    List<Player> getAllPlayers();

    /**
     * Gets the bank.
     *
     * @return the get bank value
     */
    Bank getBank();

    /**
     * Gets the board.
     *
     * @return the get board value
     */
    Board getBoard();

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
     * Gets the player by id.
     *
     * @param id the id
     * @return the get player by id value
     */
    Optional<Player> getPlayerById(int id);

    /**
     * Gets the dice result.
     *
     * @return the get dice result value
     */
    DiceResult getDiceResult();

    /**
     * Checks if the trade phase.
     *
     * @return the is trade phase value
     */
    boolean isTradePhase();

    /**
     * Gets the longest road holder.
     *
     * @return the get longest road holder value
     */
    Optional<Player> getLongestRoadHolder();

    /**
     * Gets the largest army holder.
     *
     * @return the get largest army holder value
     */
    Optional<Player> getLargestArmyHolder();

    /**
     * Gets the development card deck.
     *
     * @return the get development card deck value
     */
    List<DevelopmentCard> getDevelopmentCardDeck();
}
