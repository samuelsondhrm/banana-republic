package org.bananarepublic.api.engine;

import java.util.Collection;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.api.support.Response;

/**
 * GameCommands represents the Game commands interface.
 */
public interface GameCommands {
    /**
     * Gets the valid post placements.
     *
     * @param player the player
     * @return the get valid post placements value
     */
    Collection<Vertex> getValidPostPlacements(Player player);

    /**
     * Gets the valid road placements.
     *
     * @param player the player
     * @return the get valid road placements value
     */
    Collection<Edge> getValidRoadPlacements(Player player);

    /**
     * Gets the valid lab placements.
     *
     * @param player the player
     * @return the get valid lab placements value
     */
    Collection<Vertex> getValidLabPlacements(Player player);

    /**
     * Gets the valid initial placements.
     *
     * @return the get valid initial placements value
     */
    Collection<Vertex> getValidInitialPlacements();

    /**
     * Roll dice.
     *
     * @return the roll dice value
     */
    Response<DiceResult> rollDice();

    /**
     * Roll dice.
     *
     * @param d1 the d1
     * @param d2 the d2
     * @return the roll dice value
     */
    Response<DiceResult> rollDice(int d1, int d2);

    /**
     * Gather resource.
     *
     * @param diceNumber the dice number
     * @param board      the board
     * @return the gather resource value
     */
    Response<Void> gatherResource(int diceNumber, Board board);

    /**
     * Build road.
     *
     * @param builder the builder
     * @param board   the board
     * @param edge    the edge
     * @param bank    the bank
     * @return the build road value
     */
    Response<Void> buildRoad(Player builder, Board board, Edge edge, Bank bank);

    /**
     * Build road without charging resources (for Road Building card).
     *
     * @param builder the builder
     * @param board   the board
     * @param edge    the edge
     * @param bank    the bank
     * @param charge  whether to charge resources
     * @return the build road value
     */
    Response<Void> buildRoad(Player builder, Board board, Edge edge, Bank bank, boolean charge);

    /**
     * Build watch tower.
     *
     * @param builder the builder
     * @param board   the board
     * @param vertex  the vertex
     * @param bank    the bank
     * @return the build watch tower value
     */
    Response<Void> buildWatchTower(Player builder, Board board, Vertex vertex, Bank bank);

    /**
     * Upgrade lab.
     *
     * @param builder the builder
     * @param board   the board
     * @param vertex  the vertex
     * @return the upgrade lab value
     */
    Response<Void> upgradeLab(Player builder, Board board, Vertex vertex);

    /**
     * Buy development card.
     *
     * @param user the user
     * @return the buy development card value
     */
    Response<DevelopmentCard> buyDevelopmentCard(Player user);

    /**
     * Use development card.
     *
     * @param user the user
     * @param card the card
     * @return the use development card value
     */
    Response<Void> useDevelopmentCard(Player user, DevelopmentCard card);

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

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @return the offer trade value
     */
    Response<Void> offerTrade(Player proposer, TradeOffer trade);

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @param bank     the bank
     * @return the offer trade value
     */
    Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank);

    /**
     * Counter trade.
     *
     * @param originalProposer the original proposer
     * @param counter          the counter
     * @param proposer         the proposer
     * @return the counter trade value
     */
    Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer);

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade    the trade
     * @return the accept trade value
     */
    Response<Void> acceptTrade(Player acceptor, TradeOffer trade);

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade    the trade
     * @return the accept trade value
     */
    Response<Void> acceptTrade(Bank acceptor, TradeOffer trade);

    /**
     * Reject trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @return the reject trade value
     */
    Response<Void> rejectTrade(Player proposer, TradeOffer trade);

    /**
     * Move purple nimon.
     *
     * @param player the player
     * @param board  the board
     * @param target the target
     * @return the move purple nimon value
     */
    Response<Void> movePurpleNimon(Player player, Board board, Hex target);

    /**
     * Rob purple nimon.
     *
     * @param robber the robber
     * @param robbed the robbed
     * @return the rob purple nimon value
     */
    Response<ResourceType> robPurpleNimon(Player robber, Player robbed);

    /**
     * Update achievements.
     */
    void updateAchievements();

    /**
     * Add development card to deck.
     *
     * @param card the card
     */
    void addDevelopmentCardToDeck(DevelopmentCard card);
}
