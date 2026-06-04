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

        // Handle bank shortage
        for (Map.Entry<ResourceType, Integer> entry : resourcesToGive.entrySet()) {
            if (!state.getBank().hasResource(entry.getKey(), entry.getValue())) {
                List<Player> affectedPlayers = tiles.stream()
                        .flatMap(tile -> board.getVertices(tile).stream())
                        .filter(vertex -> vertex.getStructure() != null)
                        .map(vertex -> vertex.getStructure().getOwner())
                        .distinct()
                        .collect(Collectors.toList());

                if (affectedPlayers.size() > 1) {
                    return Response.err("Bank does not have enough resources to distribute");
                }

                // Give as much as bank has
                for (Map.Entry<ResourceType, Integer> resourceEntry : resourcesToGive.entrySet()) {
                    int available = state.getBank().getResourceCount(resourceEntry.getKey());
                    resourceEntry.setValue(Math.max(available, 0));
                }
                break;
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

        return Response.ok("Resources gathered successfully");
    }
}
