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
import java.util.Map;
import java.util.HashMap;

/**
 * Central ViewModel bridging Core (Mediator) and JavaFX View.
 * All ObservableProperty mutations MUST happen on JavaFX Application Thread.
 */
public class GameViewModel implements org.bananarepublic.view.BoardInteractionHandler {

    private final GameState gameState;
    private final GameViewModelInitializer initializer;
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

    public GameState getGameState() {
        return gameState;
    }

    java.util.function.Consumer<List<PlayerViewModel>> getOnStealTargetsFound() {
        return onStealTargetsFound;
    }

    // ========== CONSTRUCTORS ==========

    /**
     * Dummy mode — uses hardcoded test data without a real GameState.
     */
    public GameViewModel() {
        this.gameState = null;
        this.initializer = new DummyInitializer();
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        this.board = new ConcreteBoard(new DefaultBoardGenerator(42L));
        initializer.initialize(this);
    }

    /**
     * Real mode — wraps a live GameState.
     */
    public GameViewModel(GameState gameState) {
        this.gameState = gameState;
        this.initializer = new StateInitializer();
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        this.board = (ConcreteBoard) gameState.getBoard();
        initializer.initialize(this);
    }

    // ========== COMMANDS ==========

    public void rollDice() {
        rollDice(null, null);
    }

    public void rollDice(Integer manualD1, Integer manualD2) {
        initializer.rollDice(this, manualD1, manualD2);
    }

    public void buildPost(String vertexId) {
        initializer.buildPost(this, vertexId);
    }

    public void buildLab(String vertexId) {
        initializer.buildLab(this, vertexId);
    }

    public void buildRoad(String startVertexId, String endVertexId) {
        initializer.buildRoad(this, startVertexId, endVertexId);
    }

    public void setOnStealTargetsFound(java.util.function.Consumer<List<PlayerViewModel>> callback) {
        this.onStealTargetsFound = callback;
    }

    public void moveRobber(Tile targetTile) {
        initializer.moveRobber(this, targetTile);
    }

    public void stealFrom(int targetPlayerId) {
        initializer.stealFrom(this, targetPlayerId);
    }

    public void endTurn() {
        initializer.endTurn(this);
    }

    public void declareVictory() {
        initializer.declareVictory(this);
    }

    void performResourceExchange(String proposerName, String responderName,
                                 Map<ResourceType, Integer> offer,
                                 Map<ResourceType, Integer> want) {
        PlayerViewModel p1 = playerViewModels.stream()
                .filter(p -> p.nameProperty().get().equals(proposerName))
                .findFirst().orElse(null);
        PlayerViewModel p2 = playerViewModels.stream()
                .filter(p -> p.nameProperty().get().equals(responderName))
                .findFirst().orElse(null);

        if (p1 != null && p2 != null) {
            for (Map.Entry<ResourceType, Integer> entry : offer.entrySet()) {
                ResourceType type = entry.getKey();
                int amount = entry.getValue();
                if (amount > 0) {
                    p1.getCorePlayer().removeResource(type, amount);
                    p2.getCorePlayer().addResource(type, amount);
                }
            }
            for (Map.Entry<ResourceType, Integer> entry : want.entrySet()) {
                ResourceType type = entry.getKey();
                int amount = entry.getValue();
                if (amount > 0) {
                    p2.getCorePlayer().removeResource(type, amount);
                    p1.getCorePlayer().addResource(type, amount);
                }
            }
            p1.updateFromCore();
            p2.updateFromCore();
            playerViewModels.forEach(PlayerViewModel::updateFromCore);
        }
    }

    public void executeBankTrade(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want) {
        initializer.executeBankTrade(this, offer, want);
    }

    public void executePlayerTrade(String proposerName, String responderName,
                                   Map<ResourceType, Integer> offer,
                                   Map<ResourceType, Integer> want) {
        initializer.executePlayerTrade(this, proposerName, responderName, offer, want);
    }

    public void rejectPlayerTrade(String proposerName, String responderName) {
        initializer.rejectPlayerTrade(this, proposerName, responderName);
    }

    public void executeCounterOfferAccept(String proposerName, String responderName,
                                          Map<ResourceType, Integer> offer,
                                          Map<ResourceType, Integer> want) {
        initializer.executeCounterOfferAccept(this, proposerName, responderName, offer, want);
    }

    public void rejectCounterOffer(String proposerName, String responderName) {
        initializer.rejectCounterOffer(this, proposerName, responderName);
    }

    public void logCounterOfferReply(String proposerName, String responderName) {
        initializer.logCounterOfferReply(this, proposerName, responderName);
    }

    public void executeDiscard(PlayerViewModel player, Map<ResourceType, Integer> selection) {
        for (Map.Entry<ResourceType, Integer> entry : selection.entrySet()) {
            int amount = entry.getValue();
            if (amount > 0) {
                player.getCorePlayer().removeResource(entry.getKey(), amount);
            }
        }
        player.updateFromCore();
        playerViewModels.forEach(PlayerViewModel::updateFromCore);
    }

    public List<PlayerViewModel> getDiscardCandidates() {
        List<PlayerViewModel> discardQueue = new java.util.ArrayList<>();
        int activeId = currentPlayerId.get();
        PlayerViewModel activePlayer = null;

        for (PlayerViewModel p : playerViewModels) {
            if (p.resourceCountProperty().get() > 7) {
                if (p.getPlayerId() == activeId) {
                    activePlayer = p;
                } else {
                    discardQueue.add(p);
                }
            }
        }

        if (activePlayer != null) {
            discardQueue.add(0, activePlayer);
        }
        return discardQueue;
    }

    public void processDiscardQueue(List<PlayerViewModel> queue, int index,
                                    java.util.function.BiConsumer<PlayerViewModel, Runnable> showDiscardPopupFn,
                                    org.bananarepublic.viewmodel.QuadConsumer<String, String, String, Runnable> showTurnTransitionFn,
                                    Runnable onComplete) {
        if (index >= queue.size()) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        PlayerViewModel player = queue.get(index);
        int activeId = currentPlayerId.get();

        if (player.getPlayerId() == activeId) {
            showDiscardPopupFn.accept(player, () -> {
                processDiscardQueue(queue, index + 1, showDiscardPopupFn, showTurnTransitionFn, onComplete);
            });
        } else {
            showTurnTransitionFn.accept(
                "Discard Handover",
                player.nameProperty().get(),
                player.colorIdProperty().get(),
                () -> {
                    showDiscardPopupFn.accept(player, () -> {
                        processDiscardQueue(queue, index + 1, showDiscardPopupFn, showTurnTransitionFn, onComplete);
                    });
                }
            );
        }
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
        return initializer.canPlacePostAt(this, vertex);
    }

    public boolean canPlaceLabAt(Vertex vertex) {
        return initializer.canPlaceLabAt(this, vertex);
    }

    public boolean canPlaceRoadAt(Edge edge) {
        return initializer.canPlaceRoadAt(this, edge);
    }

    // ========== SYNC ==========

    void syncFromState(boolean isTurnChange) {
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

    void syncFromState() {
        syncFromState(false);
    }

    void updateBuildPermissions(Player player) {
        canBuildRoad.set(player.canBuildRoad() && player.numRoads() > 0);
        canBuildPost.set(player.canBuildPost() && player.numPosts() > 0);
        canBuildLab.set(player.canBuildLab() && player.numLabs() > 0);
        canBuyDevCard.set(player.canBuyDevelopmentCard());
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



    public ConcreteBoard getBoard() {
        return board;
    }
}
