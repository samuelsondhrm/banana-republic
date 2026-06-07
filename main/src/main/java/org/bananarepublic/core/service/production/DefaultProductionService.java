package org.bananarepublic.core.service.production;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.core.engine.GameData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DefaultProductionService implements ProductionService {
    private final GameData state;

    public DefaultProductionService(GameData state) {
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
        if (diceNumber == 7)
            return Response.ok("Purple Nimon must be moved before resources are gathered");

        List<Tile> tiles = board.getTiles().stream()
                .filter(tile -> tile.number() == diceNumber && !tile.hasPurpleNimon())
                .toList();

        Map<ResourceType, Map<Player, Integer>> demandByResource = new EnumMap<>(ResourceType.class);
        for (Tile tile : tiles) {
            ResourceType resourceType = tile.type().toResource();
            if (resourceType == null)
                continue;

            for (Vertex vertex : board.getVertices(tile)) {
                if (vertex.getStructure() != null) {
                    int amount = vertex.getStructure().getPoint();
                    demandByResource
                            .computeIfAbsent(resourceType, ignored -> new HashMap<>())
                            .merge(vertex.getStructure().getOwner(), amount, Integer::sum);
                }
            }
        }

        for (Map.Entry<ResourceType, Map<Player, Integer>> entry : demandByResource.entrySet()) {
            ResourceType resourceType = entry.getKey();
            Map<Player, Integer> playerDemand = entry.getValue();
            int totalDemand = playerDemand.values().stream().mapToInt(Integer::intValue).sum();
            int available = state.getBank().getResourceCount(resourceType);

            if (available < totalDemand && playerDemand.size() > 1) {
                continue;
            }

            for (Map.Entry<Player, Integer> demand : playerDemand.entrySet()) {
                int amount = Math.min(demand.getValue(), state.getBank().getResourceCount(resourceType));
                if (amount > 0) {
                    state.getBank().takeResource(resourceType, amount);
                    demand.getKey().addResource(resourceType, amount);
                }
            }
        }

        return Response.ok("Resources gathered successfully");
    }
}
