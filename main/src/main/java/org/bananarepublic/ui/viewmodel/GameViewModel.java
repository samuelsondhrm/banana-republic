package org.bananarepublic.ui.viewmodel;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.engine.GameEngine;

import java.util.List;
import java.util.Map;
import org.bananarepublic.core.setup.DefaultGameSetup.PlayerConfig;
import org.bananarepublic.api.plugin.bot.PlayerStrategy;
import org.bananarepublic.plugin.BotPluginService;

/**
 * Central ViewModel bridging Core (Mediator) and JavaFX View.
 * All ObservableProperty mutations MUST happen on JavaFX Application Thread.
 */
public class GameViewModel implements org.bananarepublic.ui.view.BoardInteractionHandler {

    private final GameEngine engine;
    private final org.bananarepublic.ui.command.GameUiActions actions;
    private final DefaultBoard board;

    private final IntegerProperty diceResult1 = new SimpleIntegerProperty(0);
    private final IntegerProperty diceResult2 = new SimpleIntegerProperty(0);
    private final BooleanProperty canBuildRoad = new SimpleBooleanProperty(false);
    private final BooleanProperty canBuildPost = new SimpleBooleanProperty(false);
    private final BooleanProperty canBuildLab = new SimpleBooleanProperty(false);
    private final BooleanProperty canBuyDevCard = new SimpleBooleanProperty(false);
    private final BooleanProperty isTradePhase = new SimpleBooleanProperty(false);
    private final BooleanProperty canEndTurn = new SimpleBooleanProperty(false);
    private final BooleanProperty canRollDice = new SimpleBooleanProperty(false);
    private final BooleanProperty canDeclareVictory = new SimpleBooleanProperty(false);
    private final BooleanProperty boardUpdated = new SimpleBooleanProperty(false);
    private final ObjectProperty<BoardInteractionMode> interactionMode = new SimpleObjectProperty<>(
            BoardInteractionMode.IDLE);
    private final StringProperty currentPlayerName = new SimpleStringProperty("");
    private final IntegerProperty currentPlayerId = new SimpleIntegerProperty(-1);
    private final BooleanProperty gameOver = new SimpleBooleanProperty(false);
    private final BooleanProperty boardChanged = new SimpleBooleanProperty(false);

    private final ObservableList<PlayerViewModel> playerViewModels = FXCollections.observableArrayList();
    private final BankViewModel bankViewModel = new BankViewModel();
    private final LogbookViewModel logbookViewModel = new LogbookViewModel();
    private final TurnTimer timer;
    private java.util.function.Consumer<List<PlayerViewModel>> onStealTargetsFound;

    private final Map<Integer, PlayerStrategy> botStrategies = new java.util.HashMap<>();

    public ObservableList<PlayerViewModel> getPlayers() {
        return playerViewModels;
    }

    public java.util.function.Consumer<List<PlayerViewModel>> getOnStealTargetsFound() {
        return onStealTargetsFound;
    }

    // ========== CONSTRUCTORS ==========

    public GameViewModel(GameEngine engine) {
        this.engine = engine;
        this.actions = new org.bananarepublic.ui.command.GameUiActions();
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        this.board = engine.getConcreteBoard();
        actions.initialize(this);
    }

    public void initializeBotStrategies(List<PlayerConfig> configs) {
        botStrategies.clear();
        botStrategies.putAll(new BotPluginService().loadStrategies(configs));
    }

    public Map<Integer, PlayerStrategy> getBotStrategies() {
        return botStrategies;
    }

    // ========== COMMANDS ==========

    public void rollDice() {
        rollDice(null, null);
    }

    public void rollDice(Integer manualD1, Integer manualD2) {
        actions.rollDice(this, manualD1, manualD2);
    }

    public void buildPost(String vertexId) {
        actions.buildPost(this, vertexId);
    }

    public void buildLab(String vertexId) {
        actions.buildLab(this, vertexId);
    }

    public void buildRoad(String startVertexId, String endVertexId) {
        actions.buildRoad(this, startVertexId, endVertexId);
    }

    public void buyDevCard() {
        actions.buyDevCard(this);
    }

    public void setOnStealTargetsFound(java.util.function.Consumer<List<PlayerViewModel>> callback) {
        this.onStealTargetsFound = callback;
    }

    public void moveRobber(Tile targetTile) {
        actions.moveRobber(this, targetTile);
    }

    public void stealFrom(int targetPlayerId) {
        actions.stealFrom(this, targetPlayerId);
    }

    public void endTurn() {
        actions.endTurn(this);
    }

    public void declareVictory() {
        actions.declareVictory(this);
    }

    public void performResourceExchange(String proposerName, String responderName,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want) {
        Response<Void> response = engine.exchangeResourcesByName(proposerName, responderName, offer, want);
        logbookViewModel.addEntry(response.message());
        syncFromState();
    }

    public void executeBankTrade(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want) {
        actions.executeBankTrade(this, offer, want);
    }

    public void executePlayerTrade(String proposerName, String responderName,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want) {
        actions.executePlayerTrade(this, proposerName, responderName, offer, want);
    }

    public void rejectPlayerTrade(String proposerName, String responderName) {
        actions.rejectPlayerTrade(this, proposerName, responderName);
    }

    public void executeCounterOfferAccept(String proposerName, String responderName,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want) {
        actions.executeCounterOfferAccept(this, proposerName, responderName, offer, want);
    }

    public void rejectCounterOffer(String proposerName, String responderName) {
        actions.rejectCounterOffer(this, proposerName, responderName);
    }

    public void logCounterOfferReply(String proposerName, String responderName) {
        actions.logCounterOfferReply(this, proposerName, responderName);
    }

    public void executeDiscard(PlayerViewModel player, Map<ResourceType, Integer> selection) {
        Response<Void> response = engine.discardResources(player.getCorePlayer(), selection);
        logbookViewModel.addEntry(response.message());
        syncFromState();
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
            org.bananarepublic.ui.util.QuadConsumer<String, String, String, Runnable> showTurnTransitionFn,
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
                    });
        }
    }

    // ========== TRADE ACTIONS ==========

    public Bank getBank() {
        return engine.getBank();
    }

    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        Response<Void> res = engine.offerTrade(proposer, trade);
        syncFromState();
        return res;
    }

    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        Response<Void> res = engine.offerTrade(proposer, trade, bank);
        syncFromState();
        return res;
    }

    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        Response<Void> res = engine.counterTrade(originalProposer, counter, proposer);
        syncFromState();
        return res;
    }

    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        Response<Void> res = engine.acceptTrade(acceptor, trade);
        syncFromState();
        return res;
    }

    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        Response<Void> res = engine.acceptTrade(acceptor, trade);
        syncFromState();
        return res;
    }

    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        Response<Void> res = engine.rejectTrade(proposer, trade);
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
        return actions.canPlacePostAt(this, vertex);
    }

    public boolean canPlaceLabAt(Vertex vertex) {
        return actions.canPlaceLabAt(this, vertex);
    }

    public boolean canPlaceRoadAt(Edge edge) {
        return actions.canPlaceRoadAt(this, edge);
    }

    // ========== SYNC ==========

    public void syncFromState(boolean isTurnChange) {
        if (engine == null)
            return;

        Platform.runLater(() -> {
            Player current = engine.getCurrentPlayer();
            if (current != null) {
                boolean turnChanged = (currentPlayerId.get() != current.getId());
                currentPlayerName.set(current.getName());
                currentPlayerId.set(current.getId());
                updateBuildPermissions(current);

                if (isTurnChange || turnChanged) {
                    timer.stop();
                    if (!engine.isSetupPhase() && !engine.isGameOver()) {
                        timer.start();
                    }
                }
            }

            for (PlayerViewModel pvm : playerViewModels) {
                pvm.updateFromCore();
                engine.getLongestRoadHolder()
                        .ifPresent(h -> pvm.setHasLongestRoad(h.getId() == pvm.getPlayerId()));
                engine.getLargestArmyHolder()
                        .ifPresent(h -> pvm.setHasLargestArmy(h.getId() == pvm.getPlayerId()));
            }

            for (ResourceType r : ResourceType.values()) {
                bankViewModel.setCount(r, engine.getBank().getResourceCount(r));
            }

            isTradePhase.set(engine.isTradePhase());
            canEndTurn.set(isTradePhase.get() && !engine.isGameOver());
            canRollDice.set(!engine.isTradePhase() && !engine.isSetupPhase() && !engine.isGameOver());

            engine.getWinner().ifPresent(winner -> canDeclareVictory.set(winner.getId() == currentPlayerId.get()));
            boardUpdated.set(!boardUpdated.get());
        });
    }

    public void syncFromState() {
        syncFromState(false);
    }

    public void updateBuildPermissions(Player player) {
        if (engine != null && engine.isSetupPhase()) {
            boolean hasPlacedPost = engine.hasPendingSetupRoad();
            canBuildPost.set(player.numPosts() > 0 && !hasPlacedPost);
            canBuildRoad.set(player.numRoads() > 0 && hasPlacedPost);
            canBuildLab.set(false);
        } else {
            canBuildRoad.set(player.canBuildRoad() && player.numRoads() > 0);
            canBuildPost.set(player.canBuildPost() && player.numPosts() > 0);
            canBuildLab.set(player.canBuildLab() && player.numLabs() > 0);
            canBuyDevCard.set(player.canBuyDevelopmentCard());
        }
    }

    // ========== PROPERTY GETTERS ==========

    public BooleanProperty boardUpdatedProperty() {
        return boardUpdated;
    }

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

    public BooleanProperty canEndTurnProperty() {
        return canEndTurn;
    }

    public BooleanProperty canRollDiceProperty() {
        return canRollDice;
    }

    public BooleanProperty canDeclareVictoryProperty() {
        return canDeclareVictory;
    }

    public BooleanProperty gameOverProperty() {
        return gameOver;
    }

    public BooleanProperty boardChangedProperty() {
        return boardChanged;
    }

    public void notifyBoardChanged() {
        boardChanged.set(!boardChanged.get());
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

    public GameEngine getEngine() {
        return engine;
    }

    public DefaultBoard getBoard() {
        return board;
    }
}
