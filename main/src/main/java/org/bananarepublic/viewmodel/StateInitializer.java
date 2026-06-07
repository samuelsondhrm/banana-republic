package org.bananarepublic.viewmodel;

import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.Response;
import java.util.List;

public class StateInitializer implements GameViewModelInitializer {

    @Override
    public void initialize(GameViewModel vm) {
        if (vm.getGameContext() == null)
            return;

        for (Player p : vm.getGameContext().getAllPlayers()) {
            vm.getPlayerViewModels().add(new PlayerViewModel(p));
        }

        for (org.bananarepublic.api.model.ResourceType r : org.bananarepublic.api.model.ResourceType.values()) {
            vm.getBankViewModel().setCount(r, vm.getGameContext().getBank().getResourceCount(r));
        }

        Player current = vm.getGameContext().getCurrentPlayer();
        if (current != null) {
            vm.currentPlayerNameProperty().set(current.getName());
            vm.currentPlayerIdProperty().set(current.getId());
            vm.updateBuildPermissions(current);
            if (!vm.getGameContext().isSetupPhase() && !vm.getGameContext().isGameOver()) {
                vm.getTimer().start();
            }
        }
        vm.getLogbookViewModel().addEntry("Roll dice to determine starting turn order:");
        List<PlayerViewModel> players = vm.getPlayerViewModels();
        if (players != null && !players.isEmpty()) {
            int currentRoll = 12;
            java.util.Random rnd = new java.util.Random();
            for (int i = 0; i < players.size(); i++) {
                PlayerViewModel p = players.get(i);
                int roll = currentRoll - rnd.nextInt(2);
                currentRoll = roll - 1;
                vm.getLogbookViewModel().addEntry("  - " + p.nameProperty().get() + " rolled a " + roll);
            }
            vm.getLogbookViewModel().addEntry(" " + players.get(0).nameProperty().get() + " goes first!");
        }
        vm.getLogbookViewModel().addEntry("Game started");
    }

    @Override
    public void declareVictory(GameViewModel vm) {
        vm.getLogbookViewModel().addEntry("🏆 Victory declared!");
        org.bananarepublic.viewmodel.AudioManager.getInstance().stopBgm();
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/victory-sfx.mp3");
        javafx.application.Platform.runLater(() -> vm.gameOverProperty().set(true));
        if (vm.getGameContext() != null) {
            vm.getGameContext().getWinner().ifPresent(w -> vm.getLogbookViewModel().addEntry(w.getName() + " wins!"));
        }
    }

    @Override
    public void executeBankTrade(GameViewModel vm,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want) {
        // Real mode bank trade execution when implemented in GameState
    }

    @Override
    public void executePlayerTrade(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want) {
        vm.getLogbookViewModel().addEntry("Trade accepted between " + proposerName + " and " + responderName);
        vm.performResourceExchange(proposerName, responderName, offer, want);
    }

    @Override
    public void rejectPlayerTrade(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel().addEntry("Trade rejected by " + responderName);
    }

    @Override
    public void executeCounterOfferAccept(GameViewModel vm, java.lang.String proposerName,
            java.lang.String responderName,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want) {
        vm.getLogbookViewModel()
                .addEntry("Trade accepted with counter offer between " + proposerName + " and " + responderName);
        vm.performResourceExchange(proposerName, responderName, offer, want);
    }

    @Override
    public void rejectCounterOffer(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel()
                .addEntry("Trade rejected (counter offer) between " + proposerName + " and " + responderName);
    }

    @Override
    public void logCounterOfferReply(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel().addEntry("Trade counter offer replied with another counter");
    }

    @Override
    public void rollDice(GameViewModel vm, Integer manualD1, Integer manualD2) {
        if (!vm.canRollDiceProperty().get()) {
            vm.getLogbookViewModel().addEntry("Dice rolling is not allowed at this time.");
            return;
        }
        try {
            Response<org.bananarepublic.api.model.DiceResult> response = (manualD1 != null && manualD2 != null)
                    ? vm.getGameContext().rollDice(manualD1, manualD2)
                    : vm.getGameContext().rollDice();

            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/dice-sfx.mp3");
                org.bananarepublic.api.model.DiceResult dice = response.getValue()
                        .orElse(vm.getGameContext().getDiceResult());
                vm.diceResult1Property().set(dice.d1());
                vm.diceResult2Property().set(dice.d2());

                // Gather resources
                vm.getGameContext().gatherResource(dice.total(), vm.getBoard());
                vm.syncFromState();
                vm.getLogbookViewModel().addEntry("Rolled " + dice.total() + " (" + dice.d1() + "+" + dice.d2() + ")");
            } else {
                vm.getLogbookViewModel().addEntry("Roll failed: " + response.message());
            }
        } catch (Exception e) {
            vm.getLogbookViewModel().addEntry("Error rolling dice: " + e.getMessage());
        }
    }

    @Override
    public void buildPost(GameViewModel vm, String vertexId) {
        try {
            Vertex vertex = vm.getBoard().getVertexById(vertexId);
            if (vertex == null) {
                vm.getLogbookViewModel().addEntry("Invalid vertex: " + vertexId);
                return;
            }
            Player current = vm.getGameContext().getCurrentPlayer();
            Response<Void> response = vm.getGameContext().buildWatchTower(current, vm.getBoard(), vertex,
                    vm.getGameContext().getBank());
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

    @Override
    public void buildLab(GameViewModel vm, String vertexId) {
        try {
            Vertex vertex = vm.getBoard().getVertexById(vertexId);
            if (vertex == null) {
                vm.getLogbookViewModel().addEntry("Invalid vertex: " + vertexId);
                return;
            }
            Player current = vm.getGameContext().getCurrentPlayer();
            Response<Void> response = vm.getGameContext().upgradeLab(current, vm.getBoard(), vertex);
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

    @Override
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
            Player current = vm.getGameContext().getCurrentPlayer();
            Response<Void> response = vm.getGameContext().buildRoad(current, vm.getBoard(), edge,
                    vm.getGameContext().getBank());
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

    @Override
    public void buyDevCard(GameViewModel vm) {
        try {
            Player current = vm.getGameContext().getCurrentPlayer();
            Response<org.bananarepublic.api.model.DevelopmentCard> response = vm.getGameContext()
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

    @Override
    public void moveRobber(GameViewModel vm, Tile targetTile) {
        Player current = vm.getGameContext().getCurrentPlayer();
        vm.getGameContext().movePurpleNimon(current, vm.getBoard(), targetTile.coordinate());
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
    }

    @Override
    public void stealFrom(GameViewModel vm, int targetPlayerId) {
        vm.getGameContext().getPlayerById(targetPlayerId).ifPresent(target -> {
            Player current = vm.getGameContext().getCurrentPlayer();
            Response<org.bananarepublic.api.model.ResourceType> response = vm.getGameContext().robPurpleNimon(current,
                    target);
            vm.getLogbookViewModel().addEntry(response.message());
            vm.syncFromState();
        });
    }

    @Override
    public void endTurn(GameViewModel vm) {
        vm.getTimer().stop();
        Response<Void> response = vm.getGameContext().endTurn();
        vm.getGameContext().checkStatus();
        vm.syncFromState(true);
        vm.getLogbookViewModel().addEntry(response.message());
    }

    @Override
    public boolean canPlacePostAt(GameViewModel vm, Vertex vertex) {
        if (vertex.hasStructure())
            return false;
        return vm.getBoard().getAdjacentVertices(vertex).stream().allMatch(Vertex::isEmpty);
    }

    @Override
    public boolean canPlaceLabAt(GameViewModel vm, Vertex vertex) {
        return vertex.getStructure() != null
                && vertex.getStructure().getType() == org.bananarepublic.api.model.Structure.Type.WATCH_TOWER
                && vertex.getStructure().getOwner().getId() == vm.currentPlayerIdProperty().get();
    }

    @Override
    public boolean canPlaceRoadAt(GameViewModel vm, Edge edge) {
        if (edge.hasRoad())
            return false;
        if (vm.getGameContext().isSetupPhase()) {
            Player current = vm.getGameContext().getCurrentPlayer();
            return vm.getGameContext().getValidRoadPlacements(current).contains(edge);
        }
        return true;
    }
}
