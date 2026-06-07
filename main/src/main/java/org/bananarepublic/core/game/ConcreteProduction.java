package org.bananarepublic.core.game;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.model.DiceResult;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.game.Production;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ConcreteProduction implements Production {
    private final GameContextState state;

    public ConcreteProduction(GameContextState state) {
        this.state = state;
    }

    @Override
    public Response<DiceResult> rollDice() {
        int d1 = state.getRandom().nextInt(6) + 1;
        int d2 = state.getRandom().nextInt(6) + 1;
        DiceResult lastDiceResult = new DiceResult(d1, d2);
        state.setLastDiceResult(lastDiceResult);
        return Response.ok(lastDiceResult,
                "Rolled dice: " + d1 + " and " + d2 + " (Total: " + lastDiceResult.total() + ")");
    }

    @Override
    public Response<DiceResult> rollDice(int d1, int d2) {
        DiceResult lastDiceResult = new DiceResult(d1, d2);
        state.setLastDiceResult(lastDiceResult);
        return Response.ok(lastDiceResult,
                "Rolled dice: " + d1 + " and " + d2 + " (Total: " + lastDiceResult.total() + ")");
    }

    @Override
    public Response<Void> gatherResource(int diceNumber, Board board) {
        if (diceNumber == 7) {
            return Response.err("Harusnya pindahin pencuri bang");
        }

        List<Tile> tiles = board.getTiles().stream()
                .filter(tile -> tile.number() == diceNumber && !tile.hasPurpleNimon())
                .toList();

        Map<ResourceType, Integer> resourcesToGive = new HashMap<>();
        for (Tile tile : tiles) {
            ResourceType resourceType = tile.type().toResource();
            if (resourceType == null)
                continue;

            for (Vertex vertex : board.getVertices(tile)) {
                if (vertex.getStructure() != null) {
                    int amount = vertex.getStructure().getPoint();
                    resourcesToGive.merge(resourceType, amount, Integer::sum);
                }
            }
        }

        // Handle bank shortage per resource type independently to prevent early return bugs
        boolean hasShortage = false;
        StringBuilder warningMsg = new StringBuilder();

        for (ResourceType resourceType : ResourceType.values()) {
            int required = resourcesToGive.getOrDefault(resourceType, 0);
            if (required == 0) continue;

            if (!state.getBank().hasResource(resourceType, required)) {
                hasShortage = true;
                List<Player> affectedPlayers = tiles.stream()
                        .filter(tile -> tile.type().toResource() == resourceType)
                        .flatMap(tile -> board.getVertices(tile).stream())
                        .filter(vertex -> vertex.getStructure() != null)
                        .map(vertex -> vertex.getStructure().getOwner())
                        .distinct()
                        .toList();

                if (affectedPlayers.size() > 1) {
                    // Multiple players affected: no one gets this resource type
                    resourcesToGive.put(resourceType, 0);
                    warningMsg.append("Shortage of ").append(resourceType).append(": no one receives it. ");
                } else if (affectedPlayers.size() == 1) {
                    // Only one player affected: they get as much as the bank has
                    int available = state.getBank().getResourceCount(resourceType);
                    resourcesToGive.put(resourceType, available);
                    warningMsg.append("Shortage of ").append(resourceType).append(": player only receives ").append(available).append(". ");
                }
            }
        }

        // Take resources from bank and give to players (single pass)
        for (Tile tile : tiles) {
            ResourceType resourceType = tile.type().toResource();
            if (resourceType == null)
                continue;

            for (Vertex vertex : board.getVertices(tile)) {
                if (vertex.getStructure() != null) {
                    int amount = vertex.getStructure().getPoint();
                    int available = resourcesToGive.getOrDefault(resourceType, 0);
                    int toGive = Math.min(amount, available);
                    if (toGive > 0 && state.getBank().hasResource(resourceType, toGive)) {
                        state.getBank().takeResource(resourceType, toGive);
                        vertex.getStructure().getOwner().addResource(resourceType, toGive);
                        resourcesToGive.put(resourceType, available - toGive);
                    }
                }
            }
        }

        if (hasShortage) {
            return Response.ok(warningMsg.toString().trim());
        }
        return Response.ok("Resources gathered successfully");
    }
}
