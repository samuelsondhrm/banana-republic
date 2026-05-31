package org.bananarepublic.core.action;

import org.bananarepublic.core.board.Vertex;
import org.bananarepublic.core.game.Mediator;
import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PlaceInitialPost implements FollowUpAction, Action {
    private static final String ID = "placePost";
    private int playerID;
    private boolean isSetup;
    private int postNum;
    private Mediator mediator;
    private Vertex vertex;
    private static final String MESSAGE = "place a post";

    public PlaceInitialPost(int playerID, int postNum){
        this.playerID = playerID;
        this.postNum = postNum;
        this.isSetup = false;
    }

    public void setVertex(Vertex vertex) {
        this.vertex = vertex;
    }

    @Override
    public String getID() {
        return ID;
    }

    @Override
    public int getPlayerID() {
        return playerID;
    }

    @Override
    public String getMessage() {
        return MESSAGE;
    }

    @Override
    public void setupAction(Mediator mediator, int playerID) {
        if (this.playerID != playerID) {
            throw new IllegalArgumentException("unmatched playerID");
        }
        this.mediator = mediator;
        this.isSetup = true;
    }

    @Override
    public Map<Integer, ActionResponse> execute(){
        if (!isSetup) {
            throw new IllegalStateException("this action must be set up before running");
        }

        Player player = mediator.getPlayerByID(playerID);
        if (!vertex.canPlacePost(playerID)) {
            return Map.of(player.getId(), new ActionResponse(false, "You cannot build a post in that location", null));
        }

        player.usePost();
        vertex.placePost(player);
        mediator.getSetup().setLastBuiltPost(vertex);

        Map<Integer, ActionResponse> toReturn = new java.util.HashMap<>();
        ActionResponse respToPlayer = null;
        ActionResponse respToAll = null;
        switch (postNum) {
            case 1:
                respToPlayer = new ActionResponse(true, "You placed your first post", null);
                String msg1 = String.format("%s placed their first post", player.getName());
                respToAll = new ActionResponse(true, msg1, null);
                break;
            case 2:
                respToPlayer = new ActionResponse(true, "You placed your second post and received your initial resources", null);
                String msg2 = String.format("%s placed their second settlement", player.getName());
                respToAll = new ActionResponse(true, msg2, null);

                vertex.getAdjacentTiles().forEach(t -> {
                    if (t.getType() != org.bananarepublic.core.board.TerrainType.GURUN) {
                        ResourceType res = t.getType().toResource();
                        player.addResource(res, 1, mediator.getBank());
                    }
                });
                break;
            default:
                respToPlayer = new ActionResponse(true, MESSAGE, null);
                respToAll = new ActionResponse(true, String.format("%s placed a post", player.getName()), null);
                break;
        }

        for (Player p : mediator.getPlayers()) {
            if (p.equals(player)) {
                toReturn.put(p.getId(), respToPlayer);
            } else {
                toReturn.put(p.getId(), respToAll);
            }
        }

        org.bananarepublic.core.event.GameEventPublisher.getInstance().publishActionExecuted(this, toReturn);
        return toReturn;
    }
}
