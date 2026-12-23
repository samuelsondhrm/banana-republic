package org.bananarepublic.ui.command;

import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.core.setup.StartingOrderResolver;
import org.bananarepublic.ui.util.AudioManager;
import org.bananarepublic.ui.viewmodel.BoardInteractionMode;
import org.bananarepublic.ui.viewmodel.GameViewModel;
import org.bananarepublic.ui.viewmodel.PlayerViewModel;

import java.util.List;

/**
 * GameUiActions represents the Game ui actions class.
 */
public class GameUiActions {
    /**
     * Constructs a new GameUiActions.
     */
    public GameUiActions() {
    }

    /**
     * Initialize.
     *
     * @param vm the vm
     */
    public void initialize(GameViewModel vm) {
        if (vm.getEngine() == null)
            return;

        for (Player p : vm.getEngine().getAllPlayers()) {
            vm.getPlayerViewModels().add(new PlayerViewModel(p));
        }

        for (org.bananarepublic.api.domain.ResourceType r : org.bananarepublic.api.domain.ResourceType.values()) {
            vm.getBankViewModel().setCount(r, vm.getEngine().getBank().getResourceCount(r));
        }

        Player current = vm.getEngine().getCurrentPlayer();
        if (current != null) {
            vm.currentPlayerNameProperty().set(current.getName());
            vm.currentPlayerIdProperty().set(current.getId());
            vm.updateBuildPermissions(current);
        }

        List<StartingOrderResolver.PlayerRoll> startingRollHistory = vm.getEngine().getStartingRollHistory();
        if (startingRollHistory.isEmpty()) {
            vm.getLogbookViewModel().addEntry("Game started");
            return;
        }
        vm.getLogbookViewModel().addEntry("Roll dice to determine starting turn order:");
        for (StartingOrderResolver.PlayerRoll roll : startingRollHistory) {
            StringBuilder line = new StringBuilder("  - ")
                    .append(roll.playerName())
                    .append(" rolled ")
                    .append(roll.rolls().getFirst());
            if (roll.hadTieReroll()) {
                line.append(" (tie rerolls:");
                for (int i = 1; i < roll.rolls().size(); i++) {
                    line.append(i == 1 ? " " : ", ").append(roll.rolls().get(i));
                }
                line.append(")");
            }
            vm.getLogbookViewModel().addEntry(line.toString());
        }
        List<PlayerViewModel> players = vm.getPlayerViewModels();
        if (players != null && !players.isEmpty()) {
            vm.getLogbookViewModel().addEntry(players.get(0).nameProperty().get() + " goes first!");
        }
        vm.getLogbookViewModel().addEntry("Game started");
    }

    /**
     * Declare victory.
     *
     * @param vm the vm
     */
    public void declareVictory(GameViewModel vm) {
        vm.getLogbookViewModel().addEntry("🏆 Victory declared!");
        org.bananarepublic.ui.util.AudioManager.getInstance().stopBgm();
        org.bananarepublic.ui.util.AudioManager.getInstance().playSfx("/audio/victory-sfx.mp3");
        javafx.application.Platform.runLater(() -> vm.gameOverProperty().set(true));
        if (vm.getEngine() != null) {
            vm.getEngine().getWinner().ifPresent(w -> vm.getLogbookViewModel().addEntry(w.getName() + " wins!"));
        }
    }

    /**
     * Execute bank trade.
     *
     * @param vm    the vm
     * @param offer the offer
     * @param want  the want
     */
    public void executeBankTrade(GameViewModel vm,
            java.util.Map<ResourceType, java.lang.Integer> offer,
            java.util.Map<ResourceType, java.lang.Integer> want) {
        // Filter out zero-value entries to avoid false "trade for itself" rejection
        java.util.Map<ResourceType, Integer> cleanOffer = new java.util.HashMap<>();
        for (java.util.Map.Entry<ResourceType, Integer> e : offer.entrySet()) {
            if (e.getValue() != null && e.getValue() > 0) {
                cleanOffer.put(e.getKey(), e.getValue());
            }
        }
        java.util.Map<ResourceType, Integer> cleanWant = new java.util.HashMap<>();
        for (java.util.Map.Entry<ResourceType, Integer> e : want.entrySet()) {
            if (e.getValue() != null && e.getValue() > 0) {
                cleanWant.put(e.getKey(), e.getValue());
            }
        }
        TradeOffer tradeOffer = new TradeOffer(cleanOffer, cleanWant);
        Response<Void> res = vm.acceptTrade(vm.getEngine().getBank(), tradeOffer);
        vm.getLogbookViewModel().addEntry(res.message());
    }

    /**
     * Execute player trade.
     *
     * @param vm            the vm
     * @param proposerName  the proposer name
     * @param responderName the responder name
     * @param offer         the offer
     * @param want          the want
     */
    public void executePlayerTrade(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName,
            java.util.Map<org.bananarepublic.api.domain.ResourceType, java.lang.Integer> offer,
            java.util.Map<org.bananarepublic.api.domain.ResourceType, java.lang.Integer> want) {
        vm.getLogbookViewModel().addEntry("Trade accepted between " + proposerName + " and " + responderName);
        vm.performResourceExchange(proposerName, responderName, offer, want);
    }

    /**
     * Reject player trade.
     *
     * @param vm            the vm
     * @param proposerName  the proposer name
     * @param responderName the responder name
     */
    public void rejectPlayerTrade(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel().addEntry("Trade rejected by " + responderName);
    }

    /**
     * Execute counter offer accept.
     *
     * @param vm            the vm
     * @param proposerName  the proposer name
     * @param responderName the responder name
     * @param offer         the offer
     * @param want          the want
     */
    public void executeCounterOfferAccept(GameViewModel vm, java.lang.String proposerName,
            java.lang.String responderName,
            java.util.Map<org.bananarepublic.api.domain.ResourceType, java.lang.Integer> offer,
            java.util.Map<org.bananarepublic.api.domain.ResourceType, java.lang.Integer> want) {
        vm.getLogbookViewModel()
                .addEntry("Trade accepted with counter offer between " + proposerName + " and " + responderName);
        vm.performResourceExchange(proposerName, responderName, offer, want);
    }

    /**
     * Reject counter offer.
     *
     * @param vm            the vm
     * @param proposerName  the proposer name
     * @param responderName the responder name
     */
    public void rejectCounterOffer(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel()
                .addEntry("Trade rejected (counter offer) between " + proposerName + " and " + responderName);
    }

    /**
     * Log counter offer reply.
     *
     * @param vm            the vm
     * @param proposerName  the proposer name
     * @param responderName the responder name
     */
    public void logCounterOfferReply(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel().addEntry("Trade counter offer replied with another counter");
    }

    /**
     * Roll dice.
     *
     * @param vm       the vm
     * @param manualD1 the manual d1
     * @param manualD2 the manual d2
     */
    public void rollDice(GameViewModel vm, Integer manualD1, Integer manualD2) {
        if (!vm.canRollDiceProperty().get()) {
            vm.getLogbookViewModel().addEntry("Dice rolling is not allowed at this time.");
            return;
        }
        try {
            Response<org.bananarepublic.api.domain.DiceResult> response = (manualD1 != null && manualD2 != null)
                    ? vm.getEngine().rollDice(manualD1, manualD2)
                    : vm.getEngine().rollDice();

            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/dice-sfx.mp3");
                org.bananarepublic.api.domain.DiceResult dice = response.getValue()
                        .orElse(vm.getEngine().getDiceResult());
                vm.diceResult1Property().set(dice.d1());
                // The board checks for a 7 when the second die changes, so an equal value must change too
                vm.diceResult2Property().set(0);
                vm.diceResult2Property().set(dice.d2());

                // Gather resources
                vm.getEngine().gatherResource(dice.total(), vm.getBoard());
                vm.syncFromState();
                if (dice.total() != 7) {
                    vm.getTimer().start();
                }
                vm.getLogbookViewModel().addEntry("Rolled " + dice.total() + " (" + dice.d1() + "+" + dice.d2() + ")");
            } else {
                vm.getLogbookViewModel().addEntry("Roll failed: " + response.message());
            }
        } catch (Exception e) {
            vm.getLogbookViewModel().addEntry("Error rolling dice: " + e.getMessage());
        }
    }

    /**
     * Build post.
     *
     * @param vm       the vm
     * @param vertexId the vertex id
     */
    public void buildPost(GameViewModel vm, String vertexId) {
        try {
            Vertex vertex = vm.getBoard().getVertexById(vertexId);
            if (vertex == null) {
                vm.getLogbookViewModel().addEntry("Invalid vertex: " + vertexId);
                return;
            }
            Player current = vm.getEngine().getCurrentPlayer();
            Response<Void> response = vm.getEngine().buildWatchTower(current, vm.getBoard(), vertex,
                    vm.getEngine().getBank());
            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                vm.syncFromState();
                vm.getLogbookViewModel().addEntry(response.message());
                vm.notifyBoardChanged();
            } else {
                vm.getLogbookViewModel().addEntry(response.message());
            }
        } catch (Exception e) {
            vm.getLogbookViewModel().addEntry("Error building watch tower: " + e.getMessage());
        }
        vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
    }

    /**
     * Build lab.
     *
     * @param vm       the vm
     * @param vertexId the vertex id
     */
    public void buildLab(GameViewModel vm, String vertexId) {
        try {
            Vertex vertex = vm.getBoard().getVertexById(vertexId);
            if (vertex == null) {
                vm.getLogbookViewModel().addEntry("Invalid vertex: " + vertexId);
                return;
            }
            Player current = vm.getEngine().getCurrentPlayer();
            Response<Void> response = vm.getEngine().upgradeLab(current, vm.getBoard(), vertex);
            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                vm.syncFromState();
                vm.getLogbookViewModel().addEntry(response.message());
                vm.notifyBoardChanged();
            } else {
                vm.getLogbookViewModel().addEntry(response.message());
            }
        } catch (Exception e) {
            vm.getLogbookViewModel().addEntry("Error building lab: " + e.getMessage());
        }
        vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
    }

    /**
     * Build road.
     *
     * @param vm            the vm
     * @param startVertexId the start vertex id
     * @param endVertexId   the end vertex id
     */
    public void buildRoad(GameViewModel vm, String startVertexId, String endVertexId) {
        try {
            Vertex v0 = vm.getBoard().getVertexById(startVertexId);
            Vertex v1 = vm.getBoard().getVertexById(endVertexId);
            if (v0 == null || v1 == null) {
                vm.getLogbookViewModel().addEntry("Invalid edge endpoints");
                return;
            }
            Edge edge = vm.getBoard().getEdges().stream()
                    .filter(e -> {
                        List<Vertex> endpoints = vm.getBoard().getEndpoints(e);
                        return endpoints.size() == 2
                                && ((endpoints.get(0).equals(v0) && endpoints.get(1).equals(v1))
                                        || (endpoints.get(0).equals(v1) && endpoints.get(1).equals(v0)));
                    })
                    .findFirst().orElse(null);
            if (edge == null) {
                vm.getLogbookViewModel().addEntry("No edge found between those vertices");
                return;
            }
            Player current = vm.getEngine().getCurrentPlayer();
            Response<Void> response = vm.getEngine().buildRoad(current, vm.getBoard(), edge,
                    vm.getEngine().getBank());
            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                vm.syncFromState();
                vm.getLogbookViewModel().addEntry(response.message());
                vm.notifyBoardChanged();
            } else {
                vm.getLogbookViewModel().addEntry(response.message());
            }
        } catch (Exception e) {
            vm.getLogbookViewModel().addEntry("Error building road: " + e.getMessage());
        }
        vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
    }

    /**
     * Build free road (Road Building card).
     *
     * @param vm            the vm
     * @param startVertexId the start vertex id
     * @param endVertexId   the end vertex id
     */
    public void buildFreeRoad(GameViewModel vm, String startVertexId, String endVertexId) {
        try {
            Vertex v0 = vm.getBoard().getVertexById(startVertexId);
            Vertex v1 = vm.getBoard().getVertexById(endVertexId);
            if (v0 == null || v1 == null) {
                vm.getLogbookViewModel().addEntry("Invalid edge endpoints");
                return;
            }
            Edge edge = vm.getBoard().getEdges().stream()
                    .filter(e -> {
                        List<Vertex> endpoints = vm.getBoard().getEndpoints(e);
                        return endpoints.size() == 2
                                && ((endpoints.get(0).equals(v0) && endpoints.get(1).equals(v1))
                                        || (endpoints.get(0).equals(v1) && endpoints.get(1).equals(v0)));
                    })
                    .findFirst().orElse(null);
            if (edge == null) {
                vm.getLogbookViewModel().addEntry("No edge found between those vertices");
                return;
            }
            Player current = vm.getEngine().getCurrentPlayer();
            Response<Void> response = vm.getEngine().buildRoad(current, vm.getBoard(), edge,
                    vm.getEngine().getBank(), false);
            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                vm.decrementFreeRoadsRemaining();
                vm.syncFromState();
                vm.getLogbookViewModel().addEntry(response.message());
                vm.notifyBoardChanged();
            } else {
                vm.getLogbookViewModel().addEntry(response.message());
            }
        } catch (Exception e) {
            vm.getLogbookViewModel().addEntry("Error building free road: " + e.getMessage());
        }
        continueFreeRoads(vm);
    }

    /**
     * Offers the next free road, or ends the free road mode when none is left to place.
     *
     * @param vm the vm
     */
    public void continueFreeRoads(GameViewModel vm) {
        Player current = vm.getEngine().getCurrentPlayer();
        // The board redraws its highlights only when the mode changes
        vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
        if (vm.getFreeRoadsRemaining() > 0 && current.numRoads() > 0
                && !vm.getEngine().getValidRoadPlacements(current).isEmpty()) {
            vm.interactionModeProperty().set(BoardInteractionMode.PLACING_ROAD_FREE);
        }
    }

    /**
     * Buy dev card.
     *
     * @param vm the vm
     */
    public void buyDevCard(GameViewModel vm) {
        try {
            Player current = vm.getEngine().getCurrentPlayer();
            Response<org.bananarepublic.api.domain.DevelopmentCard> response = vm.getEngine()
                    .buyDevelopmentCard(current);
            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/trade-sfx.mp3");
                vm.syncFromState();
                vm.getLogbookViewModel().addEntry("Bought a development card: "
                        + response.getValue().map(c -> c.getCardName()).orElse("Unknown"));
            } else {
                vm.getLogbookViewModel().addEntry("Buy dev card failed: " + response.message());
            }
        } catch (Exception e) {
            vm.getLogbookViewModel().addEntry("Error buying development card: " + e.getMessage());
        }
    }


    public Response<Void> playDevCard(GameViewModel vm, org.bananarepublic.api.domain.DevelopmentCard card) {
        Player current = vm.getEngine().getCurrentPlayer();
        Response<Void> response = vm.getEngine().useDevelopmentCard(current, card);
        if (response.isSuccess()) {
            AudioManager.getInstance().playSfx("/audio/click-sfx.mp3");
            vm.syncFromState();
            vm.getLogbookViewModel().addEntry("Played development card: " + card.getCardName());
            vm.notifyBoardChanged();
        } else {
            vm.getLogbookViewModel().addEntry("Play dev card failed: " + response.message());
        }
        return response;
    }

    /**
     * Move robber.
     *
     * @param vm         the vm
     * @param targetTile the target tile
     */
    public void moveRobber(GameViewModel vm, Tile targetTile) {
        Player current = vm.getEngine().getCurrentPlayer();
        vm.getEngine().movePurpleNimon(current, vm.getBoard(), targetTile.coordinate());
        vm.syncFromState();

        // Cari pemain yang punya struktur di tile target (kecuali pemain aktif dan yang
        // tidak memiliki resource)
        List<Player> stealCandidates = vm.getBoard().getVertices(targetTile).stream()
                .filter(v -> v.getStructure() != null)
                .map(v -> v.getStructure().getOwner())
                .filter(p -> p.getId() != current.getId() && p.getTotalResourceCount() > 0)
                .distinct()
                .toList();

        if (!stealCandidates.isEmpty() && vm.getOnStealTargetsFound() != null) {
            List<PlayerViewModel> targetVMs = stealCandidates.stream()
                    .map(p -> vm.getPlayerViewModels().stream()
                            .filter(pvm -> pvm.getPlayerId() == p.getId())
                            .findFirst().orElse(null))
                    .filter(java.util.Objects::nonNull)
                    .toList();

            if (!targetVMs.isEmpty()) {
                vm.getOnStealTargetsFound().accept(targetVMs);
                return;
            }
        }

        vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
        if (vm.getEngine().isTradePhase()) {
            vm.getTimer().start();
        }
    }

    /**
     * Steal from.
     *
     * @param vm             the vm
     * @param targetPlayerId the target player id
     */
    public void stealFrom(GameViewModel vm, int targetPlayerId) {
        vm.getEngine().getPlayerById(targetPlayerId).ifPresent(target -> {
            Player current = vm.getEngine().getCurrentPlayer();
            Response<org.bananarepublic.api.domain.ResourceType> response = vm.getEngine().robPurpleNimon(current,
                    target);
            vm.getLogbookViewModel().addEntry(response.message());
            vm.syncFromState();
            if (vm.getEngine().isTradePhase()) {
                vm.getTimer().start();
            }
        });
    }

    /**
     * End turn.
     *
     * @param vm the vm
     */
    public void endTurn(GameViewModel vm) {
        vm.getTimer().stop();
        vm.cancelInteraction();
        Response<Void> response = vm.getEngine().endTurn();
        vm.getEngine().checkStatus();
        vm.syncFromState(true);
        vm.getLogbookViewModel().addEntry(response.message());
    }

    /**
     * Can place post at.
     *
     * @param vm     the vm
     * @param vertex the vertex
     * @return the can place post at value
     */
    public boolean canPlacePostAt(GameViewModel vm, Vertex vertex) {
        Player current = vm.getEngine().getCurrentPlayer();
        return vm.getEngine().getValidPostPlacements(current).contains(vertex);
    }

    /**
     * Can place lab at.
     *
     * @param vm     the vm
     * @param vertex the vertex
     * @return the can place lab at value
     */
    public boolean canPlaceLabAt(GameViewModel vm, Vertex vertex) {
        return vertex.getStructure() != null
                && vertex.getStructure().getType() == org.bananarepublic.api.domain.Structure.Type.WATCH_TOWER
                && vertex.getStructure().getOwner().getId() == vm.currentPlayerIdProperty().get();
    }

    /**
     * Can place road at.
     *
     * @param vm   the vm
     * @param edge the edge
     * @return the can place road at value
     */
    public boolean canPlaceRoadAt(GameViewModel vm, Edge edge) {
        Player current = vm.getEngine().getCurrentPlayer();
        return vm.getEngine().getValidRoadPlacements(current).contains(edge);
    }
}
