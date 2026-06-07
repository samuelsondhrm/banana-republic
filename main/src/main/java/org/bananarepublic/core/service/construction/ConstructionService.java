package org.bananarepublic.core.service.construction;

import java.util.Collection;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.support.Response;

public interface ConstructionService {
    Collection<Vertex> getValidPostPlacements(Player player);

    Collection<Edge> getValidRoadPlacements(Player player);

    Collection<Vertex> getValidLabPlacements(Player player);

    Collection<Vertex> getValidInitialPlacements();

    Response<Void> buildRoad(Player builder, Board board, Edge edge, Bank bank);

    Response<Void> buildWatchTower(Player builder, Board board, Vertex vertex, Bank bank);

    Response<Void> upgradeLab(Player builder, Board board, Vertex vertex);
}
