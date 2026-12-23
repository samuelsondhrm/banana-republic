package org.bananarepublic.core.service.construction;

import java.util.Collection;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.support.Response;

/**
 * ConstructionService represents the Construction service interface.
 */
public interface ConstructionService {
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
}
