package org.bananarepublic.core.service.robber;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.engine.GameData;

import java.util.List;
import java.util.Map;

/**
 * DefaultRobberService represents the Default robber service class.
 */
public class DefaultRobberService implements RobberService {
    /**
     * The state.
     */
    private final GameData state;

    /**
     * Constructs a new DefaultRobberService.
     *
     * @param state the state
     */
    public DefaultRobberService(GameData state) {
        this.state = state;
    }

    /**
     * Move purple nimon.
     *
     * @param player the player
     * @param b the b
     * @param target the target
     * @return the move purple nimon value
     */
    @Override
    public Response<Void> movePurpleNimon(Player player, Board b, Hex target) {
        Tile targetTile = b.getTile(target).orElse(null);
        if (targetTile == null) {
            return Response.err("Target tile does not exist");
        }

        Hex currentPosition = b.getPurpleNimonPosition();
        if (currentPosition != null && currentPosition.equals(target)) {
            return Response.err("Purple Nimon is already in that position");
        }

        if (b instanceof DefaultBoard concreteBoard) {
            concreteBoard.setRobberTile(target);
        } else {
            if (currentPosition != null) {
                b.getTile(currentPosition).ifPresent(tile -> tile.setPurpleNimon(false));
            }
            targetTile.setPurpleNimon(true);
        }

        return Response.ok("Purple Nimon moved successfully");
    }

    /**
     * Rob purple nimon.
     *
     * @param robber the robber
     * @param robbed the robbed
     * @return the rob purple nimon value
     */
    @Override
    public Response<ResourceType> robPurpleNimon(Player robber, Player robbed) {
        if (robber.equals(robbed)) {
            return Response.err("You cannot rob yourself");
        }

        int totalResources = robbed.getTotalResourceCount();
        if (totalResources == 0) {
            return Response.err("The player you are trying to rob has no resources");
        }

        Hex purpleNimonPosition = state.getConcreteBoard().getPurpleNimonPosition();
        if (purpleNimonPosition == null) {
            return Response.err("Purple Nimon is not on the board");
        }
        Tile purpleNimonTile = state.getConcreteBoard().getTile(purpleNimonPosition).orElse(null);
        if (purpleNimonTile == null) {
            return Response.err("Purple Nimon is not on a valid tile");
        }
        boolean adjacentToPurpleNimon = state.getConcreteBoard().getVertices(purpleNimonTile).stream()
                .map(Vertex::getStructure)
                .anyMatch(structure -> structure != null && structure.getOwner().equals(robbed));
        if (!adjacentToPurpleNimon) {
            return Response.err("Target player has no structure adjacent to Purple Nimon");
        }

        List<ResourceType> availableResources = robbed.getAllResources().entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(Map.Entry::getKey)
                .toList();
        ResourceType stolenResource = availableResources.get(state.getRandom().nextInt(availableResources.size()));
        robbed.removeResource(stolenResource, 1);
        robber.addResource(stolenResource, 1);

        return Response.ok(stolenResource, "Robbed " + stolenResource + " from " + robbed.getName());
    }
}
