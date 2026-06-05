package org.bananarepublic.viewmodel;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.model.TradeOffer;
import org.bananarepublic.api.model.Bank;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.game.GameContext;

import java.util.List;
import java.util.Map;
import java.io.File;
import org.bananarepublic.controller.DefaultGameSetup.PlayerConfig;
import org.bananarepublic.api.model.PlayerStrategy;
import org.bananarepublic.loader.PluginLoader;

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

    java.util.function.Consumer<List<PlayerViewModel>> getOnStealTargetsFound() {
        return onStealTargetsFound;
    }

    // ========== CONSTRUCTORS ==========

    public GameViewModel(GameState gameState) {
        this.gameState = gameState;
        this.initializer = new StateInitializer();
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        this.board = (ConcreteBoard) gameState.getBoard();
        initializer.initialize(this);
    }

    public void initializeBotStrategies(List<PlayerConfig> configs) {
        for (int i = 0; i < configs.size(); i++) {
            PlayerConfig cfg = configs.get(i);
            if (cfg.type() != null && !cfg.type().equals("Human")) {
                try {
                    int playerId = i;
                    File jarFile = new File("plugins/" + cfg.type().toLowerCase());
                    if (!jarFile.exists()) {
                        jarFile = new File("main/plugins/" + cfg.type().toLowerCase());
                    }
                    if (!jarFile.exists()) {
                        jarFile = new File("../plugins/" + cfg.type().toLowerCase());
                    }

                    String botJarName = cfg.type();
                    if (botJarName.toLowerCase().endsWith(".jar")) {
                        botJarName = botJarName.substring(0, botJarName.length() - 4);
                    }
                    String botClassNameOnly = "";
                    if (botJarName.length() > 0) {
                        botClassNameOnly = botJarName.substring(0, 1).toUpperCase()
                                + botJarName.substring(1).toLowerCase();
                        if (botClassNameOnly.endsWith("bot")) {
                            botClassNameOnly = botClassNameOnly.substring(0, botClassNameOnly.length() - 3) + "Bot";
                        }
                    }
                    String botClassName = "org.bananarepublic.plugin.bot." + botClassNameOnly;

                    PlayerStrategy strategy = null;
                    try {
                        strategy = PluginLoader.loadPlugin(jarFile, botClassName, PlayerStrategy.class);
                    } catch (Exception e) {
                        strategy = PluginLoader.loadPlugin(jarFile, PlayerStrategy.class);
                    }
                    botStrategies.put(playerId, strategy);
                } catch (Exception e) {
                    System.err.println("Failed to load bot strategy for player " + cfg.name() + ": " + e.getMessage());
                }
            }
        }
    }

    public Map<Integer, PlayerStrategy> getBotStrategies() {
        return botStrategies;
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

    public void buyDevCard() {
        initializer.buyDevCard(this);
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
                    });
        }
    }

    // ========== TRADE ACTIONS ==========

    public Bank getBank() {
        return gameState.getBank();
    }

    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        Response<Void> res = gameState.offerTrade(proposer, trade);
        syncFromState();
        return res;
    }

    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        Response<Void> res = gameState.offerTrade(proposer, trade, bank);
        syncFromState();
        return res;
    }

    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        Response<Void> res = gameState.counterTrade(originalProposer, counter, proposer);
        syncFromState();
        return res;
    }

    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        Response<Void> res = gameState.acceptTrade(acceptor, trade);
        syncFromState();
        return res;
    }

    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        Response<Void> res = gameState.acceptTrade(acceptor, trade);
        syncFromState();
        return res;
    }

    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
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

    public void syncFromState(boolean isTurnChange) {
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

            isTradePhase.set(gameState.isTradePhase());
            canEndTurn.set(isTradePhase.get() && !gameState.isGameOver());
            canRollDice.set(!gameState.isTradePhase() && !gameState.isSetupPhase() && !gameState.isGameOver());

            gameState.getWinner().ifPresent(winner -> canDeclareVictory.set(winner.getId() == currentPlayerId.get()));
            boardUpdated.set(!boardUpdated.get());
        });
    }

    public void syncFromState() {
        syncFromState(false);
    }

    void updateBuildPermissions(Player player) {
        if (gameState != null && gameState.isSetupPhase()) {
            org.bananarepublic.core.game.Setup setupObj = ((org.bananarepublic.core.game.GameContext) gameState)
                    .getSetup();
            boolean hasPlacedPost = setupObj.getLastBuiltPost() != null;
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

    public GameContext getGameContext() {
        return (GameContext) gameState;
    }

    public GameState getGameState() {
        return gameState;
    }

    public ConcreteBoard getBoard() {
        return board;
    }
}
