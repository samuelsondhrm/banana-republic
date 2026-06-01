package org.bananarepublic.viewmodel;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.model.DiceResult;
import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.model.Structure;
import org.bananarepublic.api.model.TradeOffer;
import org.bananarepublic.api.model.Bank;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.model.ConcretePlayer;

import java.util.List;

/**
 * Central ViewModel bridging Core (Mediator) and JavaFX View.
 * All ObservableProperty mutations MUST happen on JavaFX Application Thread.
 */
public class GameViewModel implements org.bananarepublic.view.BoardInteractionHandler {

    private final GameState gameState;
    private final boolean isDummyMode;
    private final ConcreteBoard board;

    private final IntegerProperty diceResult1 = new SimpleIntegerProperty(0);
    private final IntegerProperty diceResult2 = new SimpleIntegerProperty(0);
    private final BooleanProperty canBuildRoad = new SimpleBooleanProperty(false);
    private final BooleanProperty canBuildPost = new SimpleBooleanProperty(false);
    private final BooleanProperty canBuildLab = new SimpleBooleanProperty(false);
    private final BooleanProperty canBuyDevCard = new SimpleBooleanProperty(false);
    private final BooleanProperty isTradePhase = new SimpleBooleanProperty(false);
    private final BooleanProperty canDeclareVictory = new SimpleBooleanProperty(false);
    private final ObjectProperty<BoardInteractionMode> interactionMode = new SimpleObjectProperty<>(
            BoardInteractionMode.IDLE);
    private final StringProperty currentPlayerName = new SimpleStringProperty("");
    private final IntegerProperty currentPlayerId = new SimpleIntegerProperty(-1);

    private final ObservableList<PlayerViewModel> playerViewModels = FXCollections.observableArrayList();
    private final BankViewModel bankViewModel = new BankViewModel();
    private final LogbookViewModel logbookViewModel = new LogbookViewModel();
    private final TurnTimer timer;
    private java.util.function.Consumer<List<PlayerViewModel>> onStealTargetsFound;

    public ObservableList<PlayerViewModel> getPlayers() {
        return playerViewModels;
    }

    // ========== CONSTRUCTORS ==========

    /**
     * Dummy mode — uses hardcoded test data without a real GameState.
     */
    public GameViewModel() {
        this.gameState = null;
        this.isDummyMode = true;
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        this.board = new ConcreteBoard(new DefaultBoardGenerator(42L));
        initDummyData();
    }

    /**
     * Real mode — wraps a live GameState.
     */
    public GameViewModel(GameState gameState) {
        this.gameState = gameState;
        this.isDummyMode = false;
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        this.board = (ConcreteBoard) gameState.getBoard();
        seedInitialState();
    }

    // ========== DUMMY MODE INIT ==========

    private void initDummyData() {
        ConcretePlayer p1 = new ConcretePlayer(0, "Kebin", "#C0392B", board);
        p1.addResource(ResourceType.WOOD, 2);
        p1.addResource(ResourceType.BRICK, 1);
        p1.addResource(ResourceType.BANANA, 1);

        ConcretePlayer p2 = new ConcretePlayer(1, "Gro", "#2980B9", board);
        p2.addResource(ResourceType.ORE, 3);
        p2.addResource(ResourceType.GRAIN, 2);

        ConcretePlayer p3 = new ConcretePlayer(2, "Stewart", "#E67E22", board);
        p3.addResource(ResourceType.WOOD, 1);
        p3.addResource(ResourceType.GRAIN, 1);
        p3.addResource(ResourceType.BANANA, 2);

        playerViewModels.addAll(
                new PlayerViewModel(p1),
                new PlayerViewModel(p2),
                new PlayerViewModel(p3));

        for (ResourceType r : ResourceType.values()) {
            bankViewModel.setCount(r, 19);
        }

        currentPlayerName.set("Kebin");
        currentPlayerId.set(0);
        updateBuildPermissions(p1);

        logbookViewModel.addEntry("Game started (dummy mode)");
        logbookViewModel.addEntry("Kebin's turn");
    }

    // ========== REAL MODE INIT ==========

    private void seedInitialState() {
        if (gameState == null)
            return;

        for (Player p : gameState.getAllPlayers()) {
            playerViewModels.add(new PlayerViewModel(p));
        }

        for (ResourceType r : ResourceType.values()) {
            bankViewModel.setCount(r, gameState.getBank().getResourceCount(r));
        }

        Player current = gameState.getCurrentPlayer();
        if (current != null) {
            currentPlayerName.set(current.getName());
            currentPlayerId.set(current.getId());
            updateBuildPermissions(current);
            if (!gameState.isSetupPhase() && !gameState.isGameOver()) {
                timer.start();
            }
        }

        logbookViewModel.addEntry("Game started");
    }

    // ========== COMMANDS ==========

    public void rollDice() {
        rollDice(null, null);
    }

    public void rollDice(Integer manualD1, Integer manualD2) {
        if (isDummyMode) {
            int d1 = manualD1 != null ? manualD1 : (int) (Math.random() * 6) + 1;
            int d2 = manualD2 != null ? manualD2 : (int) (Math.random() * 6) + 1;
            diceResult1.set(d1);
            diceResult2.set(d2);
            logbookViewModel.addEntry("Rolled " + (d1 + d2) + " (" + d1 + "+" + d2 + ")");
            AudioManager.getInstance().playSfx("/audio/dice-sfx.mp3");
            return;
        }

        try {
            Response<DiceResult> response = (manualD1 != null && manualD2 != null)
                    ? gameState.rollDice(manualD1, manualD2)
                    : gameState.rollDice();

            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/dice-sfx.mp3");
                DiceResult dice = response.getValue().orElse(gameState.getDiceResult());
                diceResult1.set(dice.d1());
                diceResult2.set(dice.d2());

                // Gather resources
                gameState.gatherResource(dice.total(), board);
                syncFromState();
                logbookViewModel.addEntry("Rolled " + dice.total() + " (" + dice.d1() + "+" + dice.d2() + ")");
            } else {
                logbookViewModel.addEntry("Roll failed: " + response.message());
            }
        } catch (Exception e) {
            logbookViewModel.addEntry("Error rolling dice: " + e.getMessage());
        }
    }

    public void buildPost(String vertexId) {
        if (isDummyMode) {
            logbookViewModel.addEntry("Watch tower built at " + vertexId + " (dummy)");
            AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
            interactionMode.set(BoardInteractionMode.IDLE);
            return;
        }

        try {
            Vertex vertex = board.getVertexById(vertexId);
            if (vertex == null) {
                logbookViewModel.addEntry("Invalid vertex: " + vertexId);
                return;
            }
            Player current = gameState.getCurrentPlayer();
            Response<Void> response = gameState.buildWatchTower(current, board, vertex, gameState.getBank());
            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                syncFromState();
                logbookViewModel.addEntry(response.message());
            } else {
                logbookViewModel.addEntry(response.message());
            }
        } catch (Exception e) {
            logbookViewModel.addEntry("Error building watch tower: " + e.getMessage());
        }
        interactionMode.set(BoardInteractionMode.IDLE);
    }

    public void buildLab(String vertexId) {
        if (isDummyMode) {
            logbookViewModel.addEntry("Lab built at " + vertexId + " (dummy)");
            AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
            interactionMode.set(BoardInteractionMode.IDLE);
            return;
        }

        try {
            Vertex vertex = board.getVertexById(vertexId);
            if (vertex == null) {
                logbookViewModel.addEntry("Invalid vertex: " + vertexId);
                return;
            }
            Player current = gameState.getCurrentPlayer();
            Response<Void> response = gameState.upgradeLab(current, board, vertex);
            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                syncFromState();
                logbookViewModel.addEntry(response.message());
            } else {
                logbookViewModel.addEntry(response.message());
            }
        } catch (Exception e) {
            logbookViewModel.addEntry("Error building lab: " + e.getMessage());
        }
        interactionMode.set(BoardInteractionMode.IDLE);
    }

    public void buildRoad(String startVertexId, String endVertexId) {
        if (isDummyMode) {
            logbookViewModel.addEntry("Road built (dummy)");
            AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
            interactionMode.set(BoardInteractionMode.IDLE);
            return;
        }

        try {
            // Find edge by endpoints
            Vertex v0 = board.getVertexById(startVertexId);
            Vertex v1 = board.getVertexById(endVertexId);
            if (v0 == null || v1 == null) {
                logbookViewModel.addEntry("Invalid edge endpoints");
                return;
            }
            Edge edge = board.getEdges().stream()
                    .filter(e -> {
                        List<Vertex> endpoints = board.getEndpoints(e);
                        return endpoints.size() == 2
                                && ((endpoints.get(0).equals(v0) && endpoints.get(1).equals(v1))
                                        || (endpoints.get(0).equals(v1) && endpoints.get(1).equals(v0)));
                    })
                    .findFirst().orElse(null);
            if (edge == null) {
                logbookViewModel.addEntry("No edge found between those vertices");
                return;
            }
            Player current = gameState.getCurrentPlayer();
            Response<Void> response = gameState.buildRoad(current, board, edge, gameState.getBank());
            if (response.isSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                syncFromState();
                logbookViewModel.addEntry(response.message());
            } else {
                logbookViewModel.addEntry(response.message());
            }
        } catch (Exception e) {
            logbookViewModel.addEntry("Error building road: " + e.getMessage());
        }
        interactionMode.set(BoardInteractionMode.IDLE);
    }

    public void setOnStealTargetsFound(java.util.function.Consumer<List<PlayerViewModel>> callback) {
        this.onStealTargetsFound = callback;
    }

    public void moveRobber(Tile targetTile) {
        if (isDummyMode) {
            for (Tile t : board.getTiles()) {
                if (t.hasPurpleNimon()) {
                    t.setPurpleNimon(false);
                    break;
                }
            }
            targetTile.setPurpleNimon(true);
            logbookViewModel.addEntry("Moved Purple Nimon to tile " + targetTile.number());

            java.util.Set<Integer> targetIds = new java.util.HashSet<>();
            for (Vertex v : board.getVertices(targetTile)) {
                if (v.getStructure() != null) {
                    int ownerId = v.getStructure().getOwner().getId();
                    if (ownerId != currentPlayerId.get()) {
                        targetIds.add(ownerId);
                    }
                }
            }

            List<PlayerViewModel> targets = playerViewModels.stream()
                    .filter(p -> targetIds.contains(p.getPlayerId()))
                    .toList();

            if (!targets.isEmpty() && onStealTargetsFound != null) {
                onStealTargetsFound.accept(targets);
            } else {
                interactionMode.set(BoardInteractionMode.IDLE);
            }
        } else {
            Player current = gameState.getCurrentPlayer();
            gameState.movePurpleNimon(current, board, targetTile.coordinate());
            syncFromState();
            interactionMode.set(BoardInteractionMode.IDLE);
        }
    }

    public void stealFrom(int targetPlayerId) {
        if (isDummyMode) {
            logbookViewModel.addEntry("Stole a card from player ID: " + targetPlayerId);
        } else {
            gameState.getPlayerById(targetPlayerId).ifPresent(target -> {
                Player current = gameState.getCurrentPlayer();
                Response<ResourceType> response = gameState.robPurpleNimon(current, target);
                logbookViewModel.addEntry(response.message());
                syncFromState();
            });
        }
    }

    public void endTurn() {
        if (isDummyMode) {
            timer.stop();
            int nextId = (currentPlayerId.get() + 1) % playerViewModels.size();
            PlayerViewModel nextPlayer = playerViewModels.get(nextId);
            currentPlayerId.set(nextId);
            currentPlayerName.set(nextPlayer.nameProperty().get());
            updateBuildPermissions(nextPlayer.getCorePlayer());
            logbookViewModel.addEntry("⏭ " + nextPlayer.nameProperty().get() + "'s turn (dummy)");
            timer.start();
            return;
        }

        timer.stop();
        Response response = gameState.endTurn();
        gameState.checkStatus();
        syncFromState(true);
        logbookViewModel.addEntry(response.message());
    }

    public void declareVictory() {
        if (isDummyMode) {
            logbookViewModel.addEntry("🏆 Victory declared (dummy)");
        } else {
            logbookViewModel.addEntry("🏆 Victory declared!");
        }
        org.bananarepublic.viewmodel.AudioManager.getInstance().stopBgm();
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/victory-sfx.mp3");
        javafx.application.Platform.runLater(() -> org.bananarepublic.view.SceneRouter.getInstance()
                .navigateTo(org.bananarepublic.view.SceneRouter.Screen.END_GAME));
        gameState.getWinner().ifPresent(w -> logbookViewModel.addEntry(w.getName() + " wins!"));
    }

    // ========== TRADE ACTIONS ==========

    public Bank getBank() {
        if (isDummyMode) {
            return new org.bananarepublic.core.model.ConcreteBank();
        }
        return gameState.getBank();
    }

    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        if (isDummyMode) {
            return Response.ok("Trade offered (dummy)");
        }
        Response<Void> res = gameState.offerTrade(proposer, trade);
        syncFromState();
        return res;
    }

    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        if (isDummyMode) {
            return Response.ok("Trade offered to Bank (dummy)");
        }
        Response<Void> res = gameState.offerTrade(proposer, trade, bank);
        syncFromState();
        return res;
    }

    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        if (isDummyMode) {
            return Response.ok("Counter trade offered (dummy)");
        }
        Response<Void> res = gameState.counterTrade(originalProposer, counter, proposer);
        syncFromState();
        return res;
    }

    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        if (isDummyMode) {
            return Response.ok("Trade accepted (dummy)");
        }
        Response<Void> res = gameState.acceptTrade(acceptor, trade);
        syncFromState();
        return res;
    }

    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        if (isDummyMode) {
            return Response.ok("Trade accepted by Bank (dummy)");
        }
        Response<Void> res = gameState.acceptTrade(acceptor, trade);
        syncFromState();
        return res;
    }

    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        if (isDummyMode) {
            return Response.ok("Trade rejected (dummy)");
        }
        Response<Void> res = gameState.rejectTrade(proposer, trade);
        syncFromState();
        return res;
    }

    // ========== INTERACTION MODE ==========

    public void enterBuildRoadMode() {
        interactionMode.set(BoardInteractionMode.PLACING_ROAD);
    }

    public void enterBuildPostMode() {
        interactionMode.set(BoardInteractionMode.PLACING_POST);
    }

    public void enterBuildLabMode() {
        interactionMode.set(BoardInteractionMode.PLACING_LAB);
    }

    public void cancelInteraction() {
        interactionMode.set(BoardInteractionMode.IDLE);
    }

    public boolean canPlacePostAt(Vertex vertex) {
        if (isDummyMode)
            return vertex.isEmpty();
        if (vertex.hasStructure())
            return false;
        // Distance rule: no adjacent vertex may have a structure
        return board.getAdjacentVertices(vertex).stream().allMatch(Vertex::isEmpty);
    }

    public boolean canPlaceLabAt(Vertex vertex) {
        if (isDummyMode) {
            return vertex.getStructure() != null
                    && vertex.getStructure().getType() == Structure.Type.WATCH_TOWER;
        }
        return vertex.getStructure() != null
                && vertex.getStructure().getType() == Structure.Type.WATCH_TOWER
                && vertex.getStructure().getOwner().getId() == currentPlayerId.get();
    }

    public boolean canPlaceRoadAt(Edge edge) {
        if (isDummyMode)
            return !edge.hasRoad();
        return !edge.hasRoad();
    }

    // ========== SYNC ==========

    private void syncFromState(boolean isTurnChange) {
        if (gameState == null)
            return;

        Platform.runLater(() -> {
            Player current = gameState.getCurrentPlayer();
            if (current != null) {
                boolean turnChanged = (currentPlayerId.get() != current.getId());
                currentPlayerName.set(current.getName());
                currentPlayerId.set(current.getId());
                updateBuildPermissions(current);

                if (isTurnChange || turnChanged) {
                    timer.stop();
                    if (!gameState.isSetupPhase() && !gameState.isGameOver()) {
                        timer.start();
                    }
                }
            }

            for (PlayerViewModel pvm : playerViewModels) {
                pvm.updateFromCore();
                gameState.getLongestRoadHolder()
                        .ifPresent(h -> pvm.setHasLongestRoad(h.getId() == pvm.getPlayerId()));
                gameState.getLargestArmyHolder()
                        .ifPresent(h -> pvm.setHasLargestArmy(h.getId() == pvm.getPlayerId()));
            }

            for (ResourceType r : ResourceType.values()) {
                bankViewModel.setCount(r, gameState.getBank().getResourceCount(r));
            }

            gameState.getWinner().ifPresent(winner -> canDeclareVictory.set(winner.getId() == currentPlayerId.get()));
        });
    }

    private void syncFromState() {
        syncFromState(false);
    }

    private void updateBuildPermissions(Player player) {
        canBuildRoad.set(player.canBuildRoad() && player.numRoads() > 0);
        canBuildPost.set(player.canBuildPost() && player.numPosts() > 0);
        canBuildLab.set(player.canBuildLab() && player.numLabs() > 0);
        canBuyDevCard.set(player.canBuyDevelopmentCard());
    }

    // ========== GameEventListener ==========

    public void onNotify(String actionId, int playerID, boolean success, String message) {
        Platform.runLater(() -> {
            if (success) {
                syncFromState(actionId.equals("rollDice") || actionId.equals("endTurn"));
            }
            logbookViewModel.addEntry(message);
        });
    }

    // ========== PROPERTY GETTERS ==========

    public IntegerProperty diceResult1Property() {
        return diceResult1;
    }

    public IntegerProperty diceResult2Property() {
        return diceResult2;
    }

    public BooleanProperty canBuildRoadProperty() {
        return canBuildRoad;
    }

    public BooleanProperty canBuildPostProperty() {
        return canBuildPost;
    }

    public BooleanProperty canBuildLabProperty() {
        return canBuildLab;
    }

    public BooleanProperty canBuyDevCardProperty() {
        return canBuyDevCard;
    }

    public BooleanProperty isTradePhaseProperty() {
        return isTradePhase;
    }

    public BooleanProperty canDeclareVictoryProperty() {
        return canDeclareVictory;
    }

    public ObjectProperty<BoardInteractionMode> interactionModeProperty() {
        return interactionMode;
    }

    public StringProperty currentPlayerNameProperty() {
        return currentPlayerName;
    }

    public IntegerProperty currentPlayerIdProperty() {
        return currentPlayerId;
    }

    public ObservableList<PlayerViewModel> getPlayerViewModels() {
        return playerViewModels;
    }

    public BankViewModel getBankViewModel() {
        return bankViewModel;
    }

    public LogbookViewModel getLogbookViewModel() {
        return logbookViewModel;
    }

    public TurnTimer getTimer() {
        return timer;
    }

    public boolean isDummyMode() {
        return isDummyMode;
    }

    public ConcreteBoard getBoard() {
        return board;
    }
}
