package org.bananarepublic.core.service.construction;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.Harbor;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.api.domain.Structure;
import org.bananarepublic.core.engine.GameData;

import java.util.Collection;
import java.util.List;

/**
 * DefaultConstructionService represents the Default construction service class.
 */
public class DefaultConstructionService implements ConstructionService {
    /**
     * The state.
     */
    private final GameData state;

    /**
     * Constructs a new DefaultConstructionService.
     *
     * @param state the state
     */
    public DefaultConstructionService(GameData state) {
        this.state = state;
    }

    /**
     * Checks if the setup phase.
     *
     * @return the is setup phase value
     */
    private boolean isSetupPhase() {
        if (state.getSetup() == null) {
            return false;
        }
        try {
            state.getSetup().getCurrentPlayerID();
            return true;
        } catch (UnsupportedOperationException e) {
            return false;
        }
    }

    /**
     * Gets the valid post placements.
     *
     * @param player the player
     * @return the get valid post placements value
     */
    @Override
    public Collection<Vertex> getValidPostPlacements(Player player) {
        if (isSetupPhase()) {
            return getValidInitialPlacements();
        }
        return state.getConcreteBoard().getVertices().stream()
                .filter(Vertex::isEmpty)
                .filter(v -> state.getConcreteBoard().getAdjacentVertices(v).stream().allMatch(Vertex::isEmpty))
                .filter(v -> state.getConcreteBoard().getAdjacentEdges(v).stream()
                        .anyMatch(e -> player.equals(e.getRoadOwner())))
                .toList();
    }

    /**
     * Gets the valid road placements.
     *
     * @param player the player
     * @return the get valid road placements value
     */
    @Override
    public Collection<Edge> getValidRoadPlacements(Player player) {
        if (isSetupPhase()) {
            Vertex lastPost = state.getSetup().getLastBuiltPost();
            if (lastPost == null) {
                return List.of();
            }
            return state.getConcreteBoard().getAdjacentEdges(lastPost).stream()
                    .filter(e -> !e.hasRoad())
                    .toList();
        }
        return state.getConcreteBoard().getEdges().stream()
                .filter(e -> !e.hasRoad())
                .filter(e -> {
                    boolean adjToStructure = state.getConcreteBoard().getEndpoints(e).stream()
                            .anyMatch(v -> v.getStructure() != null
                                    && player.equals(v.getStructure().getOwner()));
                    boolean adjToRoad = state.getConcreteBoard().getEndpoints(e).stream()
                            .anyMatch(v -> state.getConcreteBoard().getAdjacentEdges(v).stream()
                                    .anyMatch(adj -> !adj.equals(e)
                                            && player.equals(adj.getRoadOwner())));
                    return adjToStructure || adjToRoad;
                })
                .toList();
    }

    /**
     * Gets the valid lab placements.
     *
     * @param player the player
     * @return the get valid lab placements value
     */
    @Override
    public Collection<Vertex> getValidLabPlacements(Player player) {
        return state.getConcreteBoard().getVertices().stream()
                .filter(v -> v.getStructure() != null
                        && v.getStructure().getType() == Structure.Type.WATCH_TOWER
                        && player.equals(v.getStructure().getOwner()))
                .toList();
    }

    /**
     * Gets the valid initial placements.
     *
     * @return the get valid initial placements value
     */
    @Override
    public Collection<Vertex> getValidInitialPlacements() {
        return state.getConcreteBoard().getVertices().stream()
                .filter(Vertex::isEmpty)
                .filter(v -> state.getConcreteBoard().getAdjacentVertices(v).stream().allMatch(Vertex::isEmpty))
                .toList();
    }

    /**
     * Build road.
     *
     * @param builder the builder
     * @param b       the b
     * @param e       the e
     * @param bank    the bank
     * @return the build road value
     */
    @Override
    public Response<Void> buildRoad(Player builder, Board b, Edge e, Bank bank) {
        return buildRoad(builder, b, e, bank, true);
    }

    /**
     * Build road with optional charging.
     *
     * @param builder the builder
     * @param b       the b
     * @param e       the e
     * @param bank    the bank
     * @param charge  whether to charge resources
     * @return the build road value
     */
    @Override
    public Response<Void> buildRoad(Player builder, Board b, Edge e, Bank bank, boolean charge) {
        if (builder.numRoads() <= 0) {
            return Response.err("You have reached the maximum number of roads");
        }
        if (e.getRoadOwner() != null) {
            return Response.err("There is already a road in that location");
        }

        if (isSetupPhase()) {
            Vertex lastPost = state.getSetup().getLastBuiltPost();
            if (lastPost == null) {
                return Response.err("Must place a watch tower first in setup turn");
            }
            if (!state.getConcreteBoard().getEndpoints(e).contains(lastPost)) {
                return Response.err("Road must connect to the watch tower you just placed");
            }

            e.setRoad(builder);
            builder.addRoad(e);
            state.getSetup().setLastBuiltPost(null);
            state.getSetup().nextTurn();

            if (!isSetupPhase()) {
                state.setCurrentPlayerIndex(0);
                state.setTurnCounter(1);
            } else {
                int nextPlayerId = state.getSetup().getCurrentPlayerID();
                for (int i = 0; i < state.getPlayers().size(); i++) {
                    if (state.getPlayers().get(i).getId() == nextPlayerId) {
                        state.setCurrentPlayerIndex(i);
                        break;
                    }
                }
            }
            return Response.ok("Road built successfully in setup");
        }

        if (charge && !builder.canBuildRoad()) {
            return Response.err("Not enough resources to build a road");
        }

        boolean hasAdjacentEdge = state.getConcreteBoard().getAdjacentEdges(e).stream()
                .anyMatch(edge -> edge.getRoadOwner() != null && edge.getRoadOwner().equals(builder));
        boolean hasAdjacentStructure = state.getConcreteBoard().getEndpoints(e).stream()
                .anyMatch(vertex -> vertex.getStructure() != null
                        && vertex.getStructure().getOwner().equals(builder));
        if (!hasAdjacentEdge && !hasAdjacentStructure) {
            return Response.err("The road must be adjacent to your own road or structure");
        }

        if (charge) {
            builder.removeResource(ResourceType.BRICK, 1);
            builder.removeResource(ResourceType.WOOD, 1);
            bank.returnResource(ResourceType.BRICK, 1);
            bank.returnResource(ResourceType.WOOD, 1);
        }

        e.setRoad(builder);
        builder.addRoad(e);

        return Response.ok("Road built successfully");
    }

    /**
     * Build watch tower.
     *
     * @param builder the builder
     * @param b       the b
     * @param v       the v
     * @param bank    the bank
     * @return the build watch tower value
     */
    @Override
    public Response<Void> buildWatchTower(Player builder, Board b, Vertex v, Bank bank) {
        if (builder.numPosts() <= 0) {
            return Response.err("You have reached the maximum number of watch towers");
        }
        if (v.getStructure() != null) {
            return Response.err("There is already a structure in that location");
        }

        boolean adjacentHasStructure = state.getConcreteBoard().getAdjacentVertices(v).stream()
                .anyMatch(Vertex::hasStructure);
        if (adjacentHasStructure) {
            return Response.err("Watch tower must be placed at least 2 vertices away from other structures");
        }

        Harbor harbor = state.getConcreteBoard().getHarbors().stream()
                .filter(h -> h.getV0().equals(v.position()) || h.getV1().equals(v.position()))
                .findFirst()
                .orElse(null);

        if (isSetupPhase()) {
            Structure watchTower = new Structure(Structure.Type.WATCH_TOWER, builder, harbor);
            v.setStructure(watchTower);
            builder.addStructure(watchTower);
            state.getSetup().setLastBuiltPost(v);

            if (state.getSetup().isSecondRound()) {
                distributeInitialResources(builder, v, bank);
            }
            return Response.ok("Watch tower built successfully in setup");
        }

        if (!builder.canBuildPost()) {
            return Response.err("Not enough resources to build a watch tower");
        }

        boolean hasAdjacentRoad = state.getConcreteBoard().getAdjacentEdges(v).stream()
                .anyMatch(edge -> edge.getRoadOwner() != null && edge.getRoadOwner().equals(builder));
        if (!hasAdjacentRoad) {
            return Response.err("The watch tower must be adjacent to your own road");
        }

        builder.removeResource(ResourceType.BRICK, 1);
        builder.removeResource(ResourceType.WOOD, 1);
        builder.removeResource(ResourceType.GRAIN, 1);
        builder.removeResource(ResourceType.BANANA, 1);
        bank.returnResource(ResourceType.BRICK, 1);
        bank.returnResource(ResourceType.WOOD, 1);
        bank.returnResource(ResourceType.GRAIN, 1);
        bank.returnResource(ResourceType.BANANA, 1);

        Structure watchTower = new Structure(Structure.Type.WATCH_TOWER, builder, harbor);
        v.setStructure(watchTower);
        builder.addStructure(watchTower);

        return Response.ok("Watch tower built successfully");
    }

    /**
     * Upgrade lab.
     *
     * @param builder the builder
     * @param b       the b
     * @param v       the v
     * @return the upgrade lab value
     */
    @Override
    public Response<Void> upgradeLab(Player builder, Board b, Vertex v) {
        if (builder.numLabs() <= 0) {
            return Response.err("You have reached the maximum number of laboratories");
        }
        if (!builder.canBuildLab()) {
            return Response.err("Not enough resources to upgrade to a laboratory");
        }
        if (v.getStructure() == null || v.getStructure().getType() != Structure.Type.WATCH_TOWER
                || !v.getStructure().getOwner().equals(builder)) {
            return Response.err("You can only upgrade your own watch tower");
        }

        builder.removeResource(ResourceType.ORE, 3);
        builder.removeResource(ResourceType.GRAIN, 2);
        state.getBank().returnResource(ResourceType.ORE, 3);
        state.getBank().returnResource(ResourceType.GRAIN, 2);

        v.getStructure().upgrade();

        return Response.ok("Laboratory upgraded successfully");
    }

    /**
     * Distribute initial resources.
     *
     * @param builder    the builder
     * @param secondPost the second post
     * @param bank       the bank
     */
    private void distributeInitialResources(Player builder, Vertex secondPost, Bank bank) {
        for (Tile tile : state.getConcreteBoard().getAdjacentTiles(secondPost)) {
            ResourceType resourceType = tile.type().toResource();
            if (resourceType == null) {
                continue;
            }
            if (bank.getResourceCount(resourceType) > 0) {
                bank.takeResource(resourceType, 1);
                builder.addResource(resourceType, 1);
            }
        }
    }
}
