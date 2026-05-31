package org.bananarepublic.core.action;

import org.bananarepublic.core.board.Vertex;
import org.bananarepublic.core.game.Mediator;
import org.bananarepublic.core.game.Player;

import java.util.HashMap;
import java.util.Map;

public class BuildLab implements Action {
    private final Player player;
    private final Vertex vertex;
    private Mediator mediator;
    private static final String MESSAGE = "Lab is built!";
    public static final String ID = "buildLab";

    public BuildLab(Mediator m, int playerID, String vertexID) {
        this.mediator = m;
        this.player = mediator.getPlayerByID(playerID);
        if (player == null) {
            String err = String.format("No player exists with the id: %d", playerID);
            throw new IllegalArgumentException(err);
        }
        this.vertex = mediator.getBoard().getVertices().get(vertexID);
        if (vertex == null) {
            throw new IllegalArgumentException("The vertex coordinate doesn't exist");
        }
    }

    @Override
    public Map<Integer, ActionResponse> execute() {
        if (mediator.getGameStatus() == Mediator.GameStatus.PROGRESS
                && !mediator.currentPlayer().equals(player)) {
            ActionResponse resp = new ActionResponse(false, "You cannot build outside your turn!", null);
            return Map.of(player.getId(), resp);
        }

        if (!player.canBuildLab()) {
            ActionResponse resp = new ActionResponse(false, "You cannot afford a post", null);
            return Map.of(player.getId(), resp);
        }

        if (player.numLabs() <= 0) {
            ActionResponse resp = new ActionResponse(false, "You don't have cities left.", null);
            return Map.of(player.getId(), resp);
        }

        if (!vertex.canPlaceLab(player.getId())) {
            ActionResponse resp = new ActionResponse(false, "You cannot place a post here.", null);
            return Map.of(player.getId(), resp);
        }

        player.buildLab();
        player.useLab();
        vertex.placeLab(player);

        Map<Integer, ActionResponse> responses = getIntegerActionResponseMap();
        org.bananarepublic.core.event.GameEventPublisher.getInstance().publishActionExecuted(this, responses);
        return responses;
    }

    private Map<Integer, ActionResponse> getIntegerActionResponseMap() {
        ActionResponse respToPlayer = new ActionResponse(true, MESSAGE, null);
        String message = String.format("%s, built a lab", player.getName());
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
