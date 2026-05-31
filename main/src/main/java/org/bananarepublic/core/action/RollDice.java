package org.bananarepublic.core.action;

import org.bananarepublic.core.board.Tile;
import org.bananarepublic.core.game.Dice;
import org.bananarepublic.core.game.Mediator;
import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class RollDice implements FollowUpAction, Action {
    private Player player;
    private final int playerID;
    private Mediator mediator;
    private static String MESSAGE = "Start the next turn.";
    private static final String ID = "rollDice";
    private boolean isSetup = false;
    private Dice dice;

    public RollDice(Mediator m, int playerID) {
        assert m != null;
        this.mediator = m;
        this.playerID = playerID;
        this.player = m.getPlayerByID(playerID);
        if (this.player == null) {
            String err = String.format("No player exists with %d ID", this.playerID);
            throw new IllegalArgumentException(err);
        }
        if (!mediator.currentPlayer().equals(this.player)) {
            String err = String.format("Current player is not player with %d ID", this.playerID);
            throw new IllegalArgumentException(err);
        }
        this.isSetup = true;
        this.dice = new Dice();
    }

    public RollDice(int playerID) {
        this.playerID = playerID;
    }

    private Integer manualD1 = null;
    private Integer manualD2 = null;

    public void setManualRoll(int d1, int d2) {
        this.manualD1 = d1;
        this.manualD2 = d2;
    }

    @Override
    public Map<Integer, ActionResponse> execute() {

        if (!isSetup) {
            throw new UnsupportedOperationException(
                    "A follow up action must be setup before executed");
        }
        int diceRolled = (manualD1 != null && manualD2 != null) ? this.dice.rollDiceManual(manualD1, manualD2) : this.dice.roll();
        Map<Integer, Map<ResourceType, Integer>> playerResourceCount = new HashMap<>();
        Map<Integer, ActionResponse> toRet = new HashMap<>();
        if (diceRolled == 7) {
            return handleSevenRoll();
        } else {
            // standard, != 7
            Map<String, Tile> tiles = mediator.getBoard().getTiles();
            tiles.forEach((_, t) -> {
                if (!t.hasNimonUngu()) {
                    Map<Integer, Map<ResourceType, Integer>> fromTile = t.notifyVertices();

                    for (int playerID : fromTile.keySet()) {
                        if (!playerResourceCount.containsKey(playerID)) {
                            playerResourceCount.put(playerID,
                                    new HashMap<ResourceType, Integer>());
                        }

                        Map<ResourceType, Integer> resourceCount = fromTile.get(playerID);
                        Map<ResourceType, Integer> playerCount = playerResourceCount.get(playerID);

                        for (ResourceType res : resourceCount.keySet()) {
                            if (playerCount.containsKey(res)) {
                                playerCount.replace(res, playerCount.get(res) + resourceCount.get(res));
                            } else {
                                playerCount.put(res, resourceCount.get(res));
                            }

                            // player collects resource
                            mediator.getPlayerByID(playerID).addResource(res,
                                    resourceCount.get(res), mediator.getBank());
                        }
                    }
                }
            });
            for (Integer playerID : playerResourceCount.keySet()) {
                StringBuilder message = new StringBuilder();
                message.append(String.format("%d was rolled", diceRolled));
                Map<ResourceType, Integer> resourceCount = playerResourceCount
                        .get(playerID);
                for (ResourceType res : resourceCount.keySet()) {
                    switch (res) {
                        case GANDUM:
                            message.append(String.format(", you received %d GANDUM",
                                    resourceCount.get(res)));
                            break;
                        case ResourceType.PISANG:
                            message.append(String.format(", you received %d PISANG",
                                    resourceCount.get(res)));
                            break;
                        case BIJIH:
                            message.append(String.format(", you received %d BIJIH",
                                    resourceCount.get(res)));
                            break;
                        case BATU_BATA:
                            message.append(String.format(", you received %d BATU BATA",
                                    resourceCount.get(res)));
                            break;
                        case KAYU:
                            message.append(String.format(", you received %d KAYU",
                                    resourceCount.get(res)));
                            break;
                        default:
                            message.append(".");
                            break;
                    }
                }
                message.append(".");
                ActionResponse toAdd = new ActionResponse(true, message.toString(),
                        resourceCount);
                toRet.put(playerID, toAdd);
            }
            for (Player p : mediator.getPlayers()) {
                if (!toRet.containsKey(p.getId())) {
                    ActionResponse toAdd = new ActionResponse(true, String.format(
                            "%d was rolled.", diceRolled), new HashMap<ResourceType, Integer>());
                    toRet.put(p.getId(), toAdd);
                }
            }
        }
        org.bananarepublic.core.event.GameEventPublisher.getInstance().publishActionExecuted(this, toRet);
        return toRet;
    }

    private Map<Integer, ActionResponse> handleSevenRoll() {
        Map<Integer, Integer> playersToDrop = new HashMap<>();
        Map<Integer, ActionResponse> toRet = new HashMap<>();
        String message = "7 was rolled";
        for (Player p : mediator.getPlayers()) {
            int numToDrop = p.getNumResourceCards();
            playersToDrop.put(p.getId(), numToDrop);
            message += String.format(" %s must discard cards", p.getName());
        }
        if (playersToDrop.size() > 0) {
            @SuppressWarnings("unused")
            Collection<FollowUpAction> followUps = new ArrayList<>();
            message += ".";
            for (Player p : mediator.getPlayers()) {
                if (playersToDrop.containsKey(p.getId())) {
                    // drop card logic hereeeeee
                } else {
                    toRet.put(p.getId(), new ActionResponse(true, message, null));
                }
                // mediator.addFollowUp(followUps);
            }
        } else {
            ActionResponse respToAll = new ActionResponse(true,
                    "7 was rolled. No one has more than 7 cards.", null);
            ActionResponse respToPlayer = new ActionResponse(true,
                    "7 was rolled. You get to move the Robber.", null);
            for (Player p : mediator.getPlayers()) {
                if (p.equals(player)) {
                    toRet.put(p.getId(), respToPlayer);
                } else {
                    toRet.put(p.getId(), respToAll);
                }
            }
        }
        // mediator.addFollowUp(robberstuff);
        org.bananarepublic.core.event.GameEventPublisher.getInstance().publishActionExecuted(this, toRet);
        return toRet;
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
    public void setupAction(Mediator mediator, int playerID) {
        if (this.playerID != playerID) {
            throw new IllegalArgumentException("unmatched playerID");
        }
        this.mediator = mediator;
        this.player = mediator.getPlayerByID(playerID);
        if (player == null) {
            throw new IllegalArgumentException("no player exist");
        }
        if (!mediator.currentPlayer().equals(player)) {
            throw new IllegalArgumentException();
        }
        isSetup = true;
    }

    @Override
    @SuppressWarnings("static-access")
    public String getMessage() {
        return this.MESSAGE;
    }

}
