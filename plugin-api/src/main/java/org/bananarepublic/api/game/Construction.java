package org.bananarepublic.api.game;

import java.util.Collection;
import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.model.Bank;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.Response;

public interface Construction {
    Collection<Vertex> getValidPostPlacements(Player player);

    Collection<Edge> getValidRoadPlacements(Player player);

    Collection<Vertex> getValidLabPlacements(Player player);

    Collection<Vertex> getValidInitialPlacements();

    Response<Void> buildRoad(Player builder, Board b, Edge e, Bank bank);

    Response<Void> buildWatchTower(Player builder, Board b, Vertex v, Bank bank);

    Response<Void> upgradeLab(Player builder, Board b, Vertex v);
}
