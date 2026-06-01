package org.bananarepublic.api.model;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Vertex;

/**
 * Full game-state contract.
 *
 * <p>Extends {@link CardEffectContext} so a {@code GameState} reference can be
 * passed wherever only card-effect capabilities are needed.
 *
 * <p>Extends {@link TradeState} so trade-UI components can hold a {@code TradeState}
 * reference with a narrower type.
 */
public interface GameState extends CardEffectContext, TradeState {

    // ── Query ──────────────────────────────────────────────────────────────

    Player getCurrentPlayer();

    Optional<Player> getPlayerById(int id);

    DiceResult getDiceResult();

    boolean isSetupPhase();

    boolean isGameOver();

    Optional<Player> getWinner();

    Optional<Player> getLongestRoadHolder();

    Optional<Player> getLargestArmyHolder();

    // ── Valid-placement queries (used by UI highlight and bot AI) ──────────

    /** Vertices where the current player may legally place a watch tower. */
    Collection<Vertex> getValidPostPlacements(Player player);

    /** Edges where the current player may legally build a road. */
    Collection<Edge> getValidRoadPlacements(Player player);

    /** Vertices where the current player may legally upgrade to a laboratory. */
    Collection<Vertex> getValidLabPlacements(Player player);

    /** Vertices valid for initial placement (distance rule only, no road req.). */
    Collection<Vertex> getValidInitialPlacements();

    // ── Actions ────────────────────────────────────────────────────────────

    Response<DiceResult> rollDice();

    Response<DiceResult> rollDice(int d1, int d2);

    Response<Void> gatherResource(int diceNumber, Board board);

    Response<Void> buildRoad(Player builder, Board b, Edge e, Bank bank);

    Response<Void> buildWatchTower(Player builder, Board b, Vertex v, Bank bank);

    Response<Void> upgradeLab(Player builder, Board b, Vertex v);

    Response<DevelopmentCard> buyDevelopmentCard(Player user);

    Response<Void> useDevelopmentCard(Player user, DevelopmentCard card);

    Response<Void> endTurn();

    Response<Player> checkStatus();
}
