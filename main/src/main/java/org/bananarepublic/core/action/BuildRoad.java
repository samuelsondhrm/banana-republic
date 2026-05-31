package org.bananarepublic.core.action;

import org.bananarepublic.core.board.Edge;
import org.bananarepublic.core.board.Road;
import org.bananarepublic.core.board.Vertex;
import org.bananarepublic.core.game.Mediator;
import org.bananarepublic.core.game.Player;

import java.util.HashMap;
import java.util.Map;

public class BuildRoad implements Action {
    public static final String ID = "buildRoad";
    public static final String MESSAGE = "Road created!";
    private final Mediator mediator;
    private final Player player;
    private final Edge edge;
    // private final boolean mustPay;

    public BuildRoad(Mediator m, int playerID, String startID, String endID /* boolean mustPay */) {
        assert m != null : "False state";
        // this.mustPay = mustPay;
        this.mediator = m;
        this.player = mediator.getPlayerByID(playerID);
        Vertex startPoint = mediator.getBoard().getVertices().get(startID);
        Vertex endPoint = mediator.getBoard().getVertices().get(endID);

        if (startPoint == null) {
            throw new IllegalArgumentException("The starting coordinate doesn't exist");
        }
        if (endPoint == null) {
            throw new IllegalArgumentException("The starting coordinate doesn't exist");
        }
        Edge foundEdge = null;
        for (Edge e : startPoint.getAdjacentEdges()) {
            if ((e.endpoints()[0] == startPoint && e.endpoints()[1] == endPoint) ||
                    (e.endpoints()[1] == startPoint && e.endpoints()[0] == endPoint)) {
                foundEdge = e;
                break;
            }
        }
        this.edge = foundEdge;
        if (edge == null) {
            throw new IllegalArgumentException("The edge connecting start to end does not exist");
        }
        if (player == null) {
            String err = String.format("No player exists with the id: %d", playerID);
            throw new IllegalArgumentException(err);
        }
    }

    @Override
    public Map<Integer, ActionResponse> execute() {
        if (mediator.getGameStatus() == Mediator.GameStatus.PROGRESS
                && !mediator.currentPlayer().equals(player)) {
            ActionResponse resp = new ActionResponse(false, "You cannot build outside your turn!", null);
            return Map.of(player.getId(), resp);
        }

        if (!player.canBuildRoad()) {
            ActionResponse resp = new ActionResponse(false, "You cannot afford a road", null);
            return Map.of(player.getId(), resp);
        }

        if (player.numRoads() <= 0) {
            ActionResponse resp = new ActionResponse(false, "You don't have roads left.", null);
            return Map.of(player.getId(), resp);
        }

        if (!edge.canPlaceRoad(player.getId())) {
            ActionResponse resp = new ActionResponse(false, "You cannot place a post here.", null);
            return Map.of(player.getId(), resp);
        }
        Road r = new Road();
        edge.setRoad(r);
        Map<Integer, ActionResponse> responses = getIntegerActionResponseMap();
        org.bananarepublic.core.event.GameEventPublisher.getInstance().publishActionExecuted(this, responses);
        return responses;
    }

    private Map<Integer, ActionResponse> getIntegerActionResponseMap() {
        ActionResponse respToPlayer = new ActionResponse(true, MESSAGE, null);
        String message = String.format("%s, built a road", player.getName());
        ActionResponse respToAll = new ActionResponse(true, message, null);
        Map<Integer, ActionResponse> toReturn = new HashMap<>();

        for (Player p : mediator.getPlayers()) {
            if (p.equals(player)) {
                toReturn.put(player.getId(), respToPlayer);
            } else {
                toReturn.put(player.getId(), respToAll);
            }
        }
        return toReturn;
    }
}
