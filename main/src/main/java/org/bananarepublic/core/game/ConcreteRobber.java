package org.bananarepublic.core.game;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.game.Robber;
import org.bananarepublic.core.board.ConcreteBoard;

import java.util.List;
import java.util.Map;

public class ConcreteRobber implements Robber {
    private final GameContextState state;

    public ConcreteRobber(GameContextState state) {
        this.state = state;
    }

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

        if (b instanceof ConcreteBoard concreteBoard) {
            concreteBoard.setRobberTile(target);
        } else {
            if (currentPosition != null) {
                b.getTile(currentPosition).ifPresent(tile -> tile.setPurpleNimon(false));
            }
            targetTile.setPurpleNimon(true);
        }

        return Response.ok("Purple Nimon moved successfully");
    }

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
