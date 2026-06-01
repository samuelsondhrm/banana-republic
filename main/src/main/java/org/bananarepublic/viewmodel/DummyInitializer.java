package org.bananarepublic.viewmodel;

import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.model.ConcretePlayer;
import java.util.List;

public class DummyInitializer implements GameViewModelInitializer {

    @Override
    public void initialize(GameViewModel vm) {
        ConcreteBoard board = vm.getBoard();
        ConcretePlayer p1 = new ConcretePlayer(0, "Kebin", "#C0392B", board);
        p1.addResource(org.bananarepublic.api.model.ResourceType.WOOD, 2);
        p1.addResource(org.bananarepublic.api.model.ResourceType.BRICK, 1);
        p1.addResource(org.bananarepublic.api.model.ResourceType.BANANA, 1);

        ConcretePlayer p2 = new ConcretePlayer(1, "Gro", "#2980B9", board);
        p2.addResource(org.bananarepublic.api.model.ResourceType.ORE, 3);
        p2.addResource(org.bananarepublic.api.model.ResourceType.GRAIN, 2);

        ConcretePlayer p3 = new ConcretePlayer(2, "Stewart", "#E67E22", board);
        p3.addResource(org.bananarepublic.api.model.ResourceType.WOOD, 1);
        p3.addResource(org.bananarepublic.api.model.ResourceType.GRAIN, 1);
        p3.addResource(org.bananarepublic.api.model.ResourceType.BANANA, 2);

        vm.getPlayerViewModels().addAll(
                new PlayerViewModel(p1),
                new PlayerViewModel(p2),
                new PlayerViewModel(p3));

        for (org.bananarepublic.api.model.ResourceType r : org.bananarepublic.api.model.ResourceType.values()) {
            vm.getBankViewModel().setCount(r, 19);
        }

        vm.currentPlayerNameProperty().set("Kebin");
        vm.currentPlayerIdProperty().set(0);
        vm.updateBuildPermissions(p1);
        vm.canDeclareVictoryProperty().set(true);

        vm.getLogbookViewModel().addEntry("Game started (dummy mode)");
        vm.getLogbookViewModel().addEntry("Kebin's turn");
    }

    @Override
    public void declareVictory(GameViewModel vm) {
        vm.getLogbookViewModel().addEntry("🏆 Victory declared (dummy)");
        org.bananarepublic.viewmodel.AudioManager.getInstance().stopBgm();
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/victory-sfx.mp3");
        javafx.application.Platform.runLater(() -> org.bananarepublic.view.SceneRouter.getInstance()
                .navigateTo(org.bananarepublic.view.SceneRouter.Screen.END_GAME));
    }

    @Override
    public void executeBankTrade(GameViewModel vm, java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer, java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want) {
        vm.getLogbookViewModel().addEntry("Trade with Bank successful (dummy)");
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/trade-sfx.mp3");
        for (java.util.Map.Entry<org.bananarepublic.api.model.ResourceType, java.lang.Integer> entry : offer.entrySet()) {
            org.bananarepublic.api.model.ResourceType type = entry.getKey();
            int amount = entry.getValue();
            if (amount > 0) {
                vm.getPlayers().stream()
                    .filter(p -> p.getPlayerId() == vm.currentPlayerIdProperty().get())
                    .findFirst()
                    .ifPresent(p -> p.getCorePlayer().removeResource(type, amount));
            }
        }
        for (java.util.Map.Entry<org.bananarepublic.api.model.ResourceType, java.lang.Integer> entry : want.entrySet()) {
            org.bananarepublic.api.model.ResourceType type = entry.getKey();
            int amount = entry.getValue();
            if (amount > 0) {
                vm.getPlayers().stream()
                    .filter(p -> p.getPlayerId() == vm.currentPlayerIdProperty().get())
                    .findFirst()
                    .ifPresent(p -> p.getCorePlayer().addResource(type, amount));
            }
        }
        vm.getPlayers().forEach(PlayerViewModel::updateFromCore);
    }

    @Override
    public void executePlayerTrade(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName, java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer, java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want) {
        vm.getLogbookViewModel().addEntry("Trade accepted between " + proposerName + " and " + responderName + " (dummy)");
        vm.performResourceExchange(proposerName, responderName, offer, want);
    }

    @Override
    public void rejectPlayerTrade(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel().addEntry("Trade rejected by " + responderName + " (dummy)");
    }

    @Override
    public void executeCounterOfferAccept(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName, java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer, java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want) {
        vm.getLogbookViewModel().addEntry("Trade accepted with counter offer between " + proposerName + " and " + responderName + " (dummy)");
        vm.performResourceExchange(proposerName, responderName, offer, want);
    }

    @Override
    public void rejectCounterOffer(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel().addEntry("Trade rejected (counter offer) between " + proposerName + " and " + responderName + " (dummy)");
    }

    @Override
    public void logCounterOfferReply(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName) {
        vm.getLogbookViewModel().addEntry("Trade counter offer replied with another counter (dummy)");
    }

    @Override
    public void rollDice(GameViewModel vm, Integer manualD1, Integer manualD2) {
        int d1 = manualD1 != null ? manualD1 : (int) (Math.random() * 6) + 1;
        int d2 = manualD2 != null ? manualD2 : (int) (Math.random() * 6) + 1;
        vm.diceResult1Property().set(d1);
        vm.diceResult2Property().set(d2);
        vm.getLogbookViewModel().addEntry("Rolled " + (d1 + d2) + " (" + d1 + "+" + d2 + ")");
        AudioManager.getInstance().playSfx("/audio/dice-sfx.mp3");
    }

    @Override
    public void buildPost(GameViewModel vm, String vertexId) {
        vm.getLogbookViewModel().addEntry("Watch tower built at " + vertexId + " (dummy)");
        AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
        vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
    }

    @Override
    public void buildLab(GameViewModel vm, String vertexId) {
        vm.getLogbookViewModel().addEntry("Lab built at " + vertexId + " (dummy)");
        AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
        vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
    }

    @Override
    public void buildRoad(GameViewModel vm, String startVertexId, String endVertexId) {
        vm.getLogbookViewModel().addEntry("Road built (dummy)");
        AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
        vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
    }

    @Override
    public void moveRobber(GameViewModel vm, Tile targetTile) {
        for (Tile t : vm.getBoard().getTiles()) {
            if (t.hasPurpleNimon()) {
                t.setPurpleNimon(false);
                break;
            }
        }
        targetTile.setPurpleNimon(true);
        vm.getLogbookViewModel().addEntry("Moved Purple Nimon to tile " + targetTile.number());

        java.util.Set<Integer> targetIds = new java.util.HashSet<>();
        for (Vertex v : vm.getBoard().getVertices(targetTile)) {
            if (v.getStructure() != null) {
                int ownerId = v.getStructure().getOwner().getId();
                if (ownerId != vm.currentPlayerIdProperty().get()) {
                    targetIds.add(ownerId);
                }
            }
        }

        List<PlayerViewModel> targets = vm.getPlayerViewModels().stream()
                .filter(p -> targetIds.contains(p.getPlayerId()))
                .toList();

        if (!targets.isEmpty() && vm.getOnStealTargetsFound() != null) {
            vm.getOnStealTargetsFound().accept(targets);
        } else {
            vm.interactionModeProperty().set(BoardInteractionMode.IDLE);
        }
    }

    @Override
    public void stealFrom(GameViewModel vm, int targetPlayerId) {
        vm.getLogbookViewModel().addEntry("Stole a card from player ID: " + targetPlayerId);
    }

    @Override
    public void endTurn(GameViewModel vm) {
        vm.getTimer().stop();
        int nextId = (vm.currentPlayerIdProperty().get() + 1) % vm.getPlayerViewModels().size();
        PlayerViewModel nextPlayer = vm.getPlayerViewModels().get(nextId);
        vm.currentPlayerIdProperty().set(nextId);
        vm.currentPlayerNameProperty().set(nextPlayer.nameProperty().get());
        vm.updateBuildPermissions(nextPlayer.getCorePlayer());
        vm.getLogbookViewModel().addEntry("⏭ " + nextPlayer.nameProperty().get() + "'s turn (dummy)");
        vm.getTimer().start();
    }

    @Override
    public boolean canPlacePostAt(GameViewModel vm, Vertex vertex) {
        return vertex.isEmpty();
    }

    @Override
    public boolean canPlaceLabAt(GameViewModel vm, Vertex vertex) {
        return vertex.getStructure() != null
                && vertex.getStructure().getType() == org.bananarepublic.api.model.Structure.Type.WATCH_TOWER;
    }

    @Override
    public boolean canPlaceRoadAt(GameViewModel vm, Edge edge) {
        return !edge.hasRoad();
    }
}
