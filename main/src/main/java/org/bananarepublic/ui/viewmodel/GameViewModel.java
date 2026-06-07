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

    /**
     * The engine.
     */
    private final GameEngine engine;
    /**
     * The actions.
     */
    private final org.bananarepublic.ui.command.GameUiActions actions;
    /**
     * The board.
     */
    private final DefaultBoard board;

    /**
     * The dice result1.
     */
    private final IntegerProperty diceResult1 = new SimpleIntegerProperty(0);
    /**
     * The dice result2.
     */
    private final IntegerProperty diceResult2 = new SimpleIntegerProperty(0);
    /**
     * The can build road.
     */
    private final BooleanProperty canBuildRoad = new SimpleBooleanProperty(false);
    /**
     * The can build post.
     */
    private final BooleanProperty canBuildPost = new SimpleBooleanProperty(false);
    /**
     * The can build lab.
     */
    private final BooleanProperty canBuildLab = new SimpleBooleanProperty(false);
    /**
     * The can buy dev card.
     */
    private final BooleanProperty canBuyDevCard = new SimpleBooleanProperty(false);
    /**
     * Flag indicating whether trade phase.
     */
    private final BooleanProperty isTradePhase = new SimpleBooleanProperty(false);
    /**
     * The can end turn.
     */
    private final BooleanProperty canEndTurn = new SimpleBooleanProperty(false);
    /**
     * The can roll dice.
     */
    private final BooleanProperty canRollDice = new SimpleBooleanProperty(false);
    /**
     * The can declare victory.
     */
    private final BooleanProperty canDeclareVictory = new SimpleBooleanProperty(false);
    /**
     * The board updated.
     */
    private final BooleanProperty boardUpdated = new SimpleBooleanProperty(false);
    /**
     * The interaction mode.
     */
    private final ObjectProperty<BoardInteractionMode> interactionMode = new SimpleObjectProperty<>(
            BoardInteractionMode.IDLE);
    /**
     * The current player name.
     */
    private final StringProperty currentPlayerName = new SimpleStringProperty("");
    /**
     * The current player id.
     */
    private final IntegerProperty currentPlayerId = new SimpleIntegerProperty(-1);
    /**
     * The game over.
     */
    private final BooleanProperty gameOver = new SimpleBooleanProperty(false);
    /**
     * The board changed.
     */
    private final BooleanProperty boardChanged = new SimpleBooleanProperty(false);

    /**
     * The player view models.
     */
    private final ObservableList<PlayerViewModel> playerViewModels = FXCollections.observableArrayList();
    /**
     * The bank view model.
     */
    private final BankViewModel bankViewModel = new BankViewModel();
    /**
     * The logbook view model.
     */
    private final LogbookViewModel logbookViewModel = new LogbookViewModel();
    /**
     * The timer.
     */
    private final TurnTimer timer;
    /**
     * The on steal targets found.
     */
    private java.util.function.Consumer<List<PlayerViewModel>> onStealTargetsFound;

    /**
     * The bot strategies.
     */
    private final Map<Integer, PlayerStrategy> botStrategies = new java.util.HashMap<>();

    /**
     * Gets the players.
     *
     * @return the get players value
     */
    public ObservableList<PlayerViewModel> getPlayers() {
        return playerViewModels;
    }

    /**
     * Gets the on steal targets found.
     *
     * @return the get on steal targets found value
     */
    public java.util.function.Consumer<List<PlayerViewModel>> getOnStealTargetsFound() {
        return onStealTargetsFound;
    }

    // ========== CONSTRUCTORS ==========

    /**
     * Constructs a new GameViewModel.
     *
     * @param engine the engine
     */
    public GameViewModel(GameEngine engine) {
        this.engine = engine;
        this.actions = new org.bananarepublic.ui.command.GameUiActions();
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        this.board = engine.getConcreteBoard();
        actions.initialize(this);
    }

    /**
     * Initialize bot strategies.
     *
     * @param configs the configs
     */
    public void initializeBotStrategies(List<PlayerConfig> configs) {
        botStrategies.clear();
        botStrategies.putAll(new BotPluginService().loadStrategies(configs));
    }

    /**
     * Gets the bot strategies.
     *
     * @return the get bot strategies value
     */
    public Map<Integer, PlayerStrategy> getBotStrategies() {
        return botStrategies;
    }

    // ========== COMMANDS ==========

    /**
     * Roll dice.
     */
    public void rollDice() {
        rollDice(null, null);
    }

    /**
     * Roll dice.
     *
     * @param manualD1 the manual d1
     * @param manualD2 the manual d2
     */
    public void rollDice(Integer manualD1, Integer manualD2) {
        actions.rollDice(this, manualD1, manualD2);
    }

    /**
     * Build post.
     *
     * @param vertexId the vertex id
     */
    public void buildPost(String vertexId) {
        actions.buildPost(this, vertexId);
    }

    /**
     * Build lab.
     *
     * @param vertexId the vertex id
     */
    public void buildLab(String vertexId) {
        actions.buildLab(this, vertexId);
    }

    /**
     * Build road.
     *
     * @param startVertexId the start vertex id
     * @param endVertexId the end vertex id
     */
    public void buildRoad(String startVertexId, String endVertexId) {
        actions.buildRoad(this, startVertexId, endVertexId);
    }

    /**
     * Buy dev card.
     */
    public void buyDevCard() {
        actions.buyDevCard(this);
    }

    /**
     * Sets the on steal targets found.
     *
     * @param callback the callback
     */
    public void setOnStealTargetsFound(java.util.function.Consumer<List<PlayerViewModel>> callback) {
        this.onStealTargetsFound = callback;
    }

    /**
     * Move robber.
     *
     * @param targetTile the target tile
     */
    public void moveRobber(Tile targetTile) {
        actions.moveRobber(this, targetTile);
    }

    /**
     * Steal from.
     *
     * @param targetPlayerId the target player id
     */
    public void stealFrom(int targetPlayerId) {
        actions.stealFrom(this, targetPlayerId);
    }

    /**
     * End turn.
     */
    public void endTurn() {
        actions.endTurn(this);
    }

    /**
     * Declare victory.
     */
    public void declareVictory() {
        actions.declareVictory(this);
    }

    /**
     * Perform resource exchange.
     *
     * @param proposerName the proposer name
     * @param responderName the responder name
     * @param offer the offer
     * @param want the want
     */
    public void performResourceExchange(String proposerName, String responderName,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want) {
        Response<Void> response = engine.exchangeResourcesByName(proposerName, responderName, offer, want);
        logbookViewModel.addEntry(response.message());
        syncFromState();
    }

    /**
     * Execute bank trade.
     *
     * @param offer the offer
     * @param want the want
     */
    public void executeBankTrade(Map<ResourceType, Integer> offer, Map<ResourceType, Integer> want) {
        actions.executeBankTrade(this, offer, want);
    }

    /**
     * Execute player trade.
     *
     * @param proposerName the proposer name
     * @param responderName the responder name
     * @param offer the offer
     * @param want the want
     */
    public void executePlayerTrade(String proposerName, String responderName,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want) {
        actions.executePlayerTrade(this, proposerName, responderName, offer, want);
    }

    /**
     * Reject player trade.
     *
     * @param proposerName the proposer name
     * @param responderName the responder name
     */
    public void rejectPlayerTrade(String proposerName, String responderName) {
        actions.rejectPlayerTrade(this, proposerName, responderName);
    }

    /**
     * Execute counter offer accept.
     *
     * @param proposerName the proposer name
     * @param responderName the responder name
     * @param offer the offer
     * @param want the want
     */
    public void executeCounterOfferAccept(String proposerName, String responderName,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want) {
        actions.executeCounterOfferAccept(this, proposerName, responderName, offer, want);
    }

    /**
     * Reject counter offer.
     *
     * @param proposerName the proposer name
     * @param responderName the responder name
     */
    public void rejectCounterOffer(String proposerName, String responderName) {
        actions.rejectCounterOffer(this, proposerName, responderName);
    }

    /**
     * Log counter offer reply.
     *
     * @param proposerName the proposer name
     * @param responderName the responder name
     */
    public void logCounterOfferReply(String proposerName, String responderName) {
        actions.logCounterOfferReply(this, proposerName, responderName);
    }

    /**
     * Execute discard.
     *
     * @param player the player
     * @param selection the selection
     */
    public void executeDiscard(PlayerViewModel player, Map<ResourceType, Integer> selection) {
        Response<Void> response = engine.discardResources(player.getCorePlayer(), selection);
        logbookViewModel.addEntry(response.message());
        syncFromState();
    }

    /**
     * Gets the discard candidates.
     *
     * @return the get discard candidates value
     */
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

    /**
     * Process discard queue.
     *
     * @param queue the queue
     * @param index the index
     * @param showDiscardPopupFn the show discard popup fn
     * @param showTurnTransitionFn the show turn transition fn
     * @param onComplete the on complete
     */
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

    /**
     * Gets the bank.
     *
     * @return the get bank value
     */
    public Bank getBank() {
        return engine.getBank();
    }

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade the trade
     * @return the offer trade value
     */
    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        Response<Void> res = engine.offerTrade(proposer, trade);
        syncFromState();
        return res;
    }

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade the trade
     * @param bank the bank
     * @return the offer trade value
     */
    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        Response<Void> res = engine.offerTrade(proposer, trade, bank);
        syncFromState();
        return res;
    }

    /**
     * Counter trade.
     *
     * @param originalProposer the original proposer
     * @param counter the counter
     * @param proposer the proposer
     * @return the counter trade value
     */
    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        Response<Void> res = engine.counterTrade(originalProposer, counter, proposer);
        syncFromState();
        return res;
    }

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade the trade
     * @return the accept trade value
     */
    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        Response<Void> res = engine.acceptTrade(acceptor, trade);
        syncFromState();
        return res;
    }

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade the trade
     * @return the accept trade value
     */
    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        Response<Void> res = engine.acceptTrade(acceptor, trade);
        syncFromState();
        return res;
    }

    /**
     * Reject trade.
     *
     * @param proposer the proposer
     * @param trade the trade
     * @return the reject trade value
     */
    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        Response<Void> res = engine.rejectTrade(proposer, trade);
        syncFromState();
        return res;
    }

    // ========== INTERACTION MODE ==========

    /**
     * Enter build road mode.
     */
    public void enterBuildRoadMode() {
        interactionMode.set(BoardInteractionMode.PLACING_ROAD);
    }

    /**
     * Enter build post mode.
     */
    public void enterBuildPostMode() {
        interactionMode.set(BoardInteractionMode.PLACING_POST);
    }

    /**
     * Enter build lab mode.
     */
    public void enterBuildLabMode() {
        interactionMode.set(BoardInteractionMode.PLACING_LAB);
    }

    /**
     * Cancel interaction.
     */
    public void cancelInteraction() {
        interactionMode.set(BoardInteractionMode.IDLE);
    }

    /**
     * Can place post at.
     *
     * @param vertex the vertex
     * @return the can place post at value
     */
    public boolean canPlacePostAt(Vertex vertex) {
        return actions.canPlacePostAt(this, vertex);
    }

    /**
     * Can place lab at.
     *
     * @param vertex the vertex
     * @return the can place lab at value
     */
    public boolean canPlaceLabAt(Vertex vertex) {
        return actions.canPlaceLabAt(this, vertex);
    }

    /**
     * Can place road at.
     *
     * @param edge the edge
     * @return the can place road at value
     */
    public boolean canPlaceRoadAt(Edge edge) {
        return actions.canPlaceRoadAt(this, edge);
    }

    // ========== SYNC ==========

    /**
     * Sync from state.
     *
     * @param isTurnChange the is turn change
     */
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

    /**
     * Sync from state.
     */
    public void syncFromState() {
        syncFromState(false);
    }

    /**
     * Update build permissions.
     *
     * @param player the player
     */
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

    /**
     * Board updated property.
     *
     * @return the board updated property value
     */
    public BooleanProperty boardUpdatedProperty() {
        return boardUpdated;
    }

    /**
     * Dice result1 property.
     *
     * @return the dice result1 property value
     */
    public IntegerProperty diceResult1Property() {
        return diceResult1;
    }

    /**
     * Dice result2 property.
     *
     * @return the dice result2 property value
     */
    public IntegerProperty diceResult2Property() {
        return diceResult2;
    }

    /**
     * Can build road property.
     *
     * @return the can build road property value
     */
    public BooleanProperty canBuildRoadProperty() {
        return canBuildRoad;
    }

    /**
     * Can build post property.
     *
     * @return the can build post property value
     */
    public BooleanProperty canBuildPostProperty() {
        return canBuildPost;
    }

    /**
     * Can build lab property.
     *
     * @return the can build lab property value
     */
    public BooleanProperty canBuildLabProperty() {
        return canBuildLab;
    }

    /**
     * Can buy dev card property.
     *
     * @return the can buy dev card property value
     */
    public BooleanProperty canBuyDevCardProperty() {
        return canBuyDevCard;
    }

    /**
     * Checks if the trade phase property.
     *
     * @return the is trade phase property value
     */
    public BooleanProperty isTradePhaseProperty() {
        return isTradePhase;
    }

    /**
     * Can end turn property.
     *
     * @return the can end turn property value
     */
    public BooleanProperty canEndTurnProperty() {
        return canEndTurn;
    }

    /**
     * Can roll dice property.
     *
     * @return the can roll dice property value
     */
    public BooleanProperty canRollDiceProperty() {
        return canRollDice;
    }

    /**
     * Can declare victory property.
     *
     * @return the can declare victory property value
     */
    public BooleanProperty canDeclareVictoryProperty() {
        return canDeclareVictory;
    }

    /**
     * Game over property.
     *
     * @return the game over property value
     */
    public BooleanProperty gameOverProperty() {
        return gameOver;
    }

    /**
     * Board changed property.
     *
     * @return the board changed property value
     */
    public BooleanProperty boardChangedProperty() {
        return boardChanged;
    }

    /**
     * Notify board changed.
     */
    public void notifyBoardChanged() {
        boardChanged.set(!boardChanged.get());
    }

    /**
     * Interaction mode property.
     *
     * @return the interaction mode property value
     */
    public ObjectProperty<BoardInteractionMode> interactionModeProperty() {
        return interactionMode;
    }

    /**
     * Current player name property.
     *
     * @return the current player name property value
     */
    public StringProperty currentPlayerNameProperty() {
        return currentPlayerName;
    }

    /**
     * Current player id property.
     *
     * @return the current player id property value
     */
    public IntegerProperty currentPlayerIdProperty() {
        return currentPlayerId;
    }

    /**
     * Gets the player view models.
     *
     * @return the get player view models value
     */
    public ObservableList<PlayerViewModel> getPlayerViewModels() {
        return playerViewModels;
    }

    /**
     * Gets the bank view model.
     *
     * @return the get bank view model value
     */
    public BankViewModel getBankViewModel() {
        return bankViewModel;
    }

    /**
     * Gets the logbook view model.
     *
     * @return the get logbook view model value
     */
    public LogbookViewModel getLogbookViewModel() {
        return logbookViewModel;
    }

    /**
     * Gets the timer.
     *
     * @return the get timer value
     */
    public TurnTimer getTimer() {
        return timer;
    }

    /**
     * Gets the engine.
     *
     * @return the get engine value
     */
    public GameEngine getEngine() {
        return engine;
    }

    /**
     * Gets the board.
     *
     * @return the get board value
     */
    public DefaultBoard getBoard() {
        return board;
    }
}
