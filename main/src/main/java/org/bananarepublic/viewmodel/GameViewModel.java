package org.bananarepublic.viewmodel;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import org.bananarepublic.core.action.*;
import org.bananarepublic.core.game.*;
import org.bananarepublic.core.board.Board;

import java.util.List;
import java.util.Map;

/**
 * Central ViewModel bridging Core (Mediator) and JavaFX View.
 * Implements GameEventListener to receive notifications after Actions execute.
 * 
 * All ObservableProperty mutations MUST happen on JavaFX Application Thread.
 */
public class GameViewModel implements GameEventListener, org.bananarepublic.view.BoardInteractionHandler {

    // === Core reference ===
    private final Mediator mediator;
    private final boolean isDummyMode;
    private Board dummyBoard; // cached board for dummy mode

    // === Observable Properties (bound by GameController) ===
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
     * Dummy mode — all properties use hardcoded test data.
     * Use this while Core team integration is pending.
     */
    public GameViewModel() {
        this.mediator = null;
        this.isDummyMode = true;
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        this.dummyBoard = new Board();
        initDummyData();
    }

    /**
     * Real mode — wraps Mediator, queries live game state.
     * Call mediator.registerListener(this) once Core team adds support.
     */
    public GameViewModel(Mediator mediator) {
        this.mediator = mediator;
        this.isDummyMode = false;
        this.timer = new TurnTimer(90);
        this.timer.setOnTimeUp(() -> Platform.runLater(this::endTurn));
        // mediator.registerListener(this); // Uncomment when Core adds this
        seedInitialState();
    }

    // ========== DUMMY MODE INIT ==========

    private void initDummyData() {
        // Create dummy players
        HumanPlayer p1 = new HumanPlayer("Kebin", 0, "red");
        p1.addResource(ResourceType.KAYU, 2);
        p1.addResource(ResourceType.BATU_BATA, 1);
        p1.addResource(ResourceType.PISANG, 1);

        HumanPlayer p2 = new HumanPlayer("Gro", 1, "blue");
        p2.addResource(ResourceType.BIJIH, 3);
        p2.addResource(ResourceType.GANDUM, 2);

        HumanPlayer p3 = new HumanPlayer("Stewart", 2, "orange");
        p3.addResource(ResourceType.KAYU, 1);
        p3.addResource(ResourceType.GANDUM, 1);
        p3.addResource(ResourceType.PISANG, 2);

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
        if (mediator == null)
            return;

        for (Player p : mediator.getPlayers()) {
            playerViewModels.add(new PlayerViewModel(p));
        }

        Bank bank = mediator.getBank();
        if (bank instanceof FiniteBank) {
            FiniteBank fb = (FiniteBank) bank;
            for (ResourceType r : ResourceType.values()) {
                bankViewModel.setCount(r, fb.getAvailableSupply(r));
            }
        }

        Player current = mediator.currentPlayer();
        if (current != null) {
            currentPlayerName.set(current.getName());
            currentPlayerId.set(current.getId());
            updateBuildPermissions(current);
            if (mediator.getGameStatus() == Mediator.GameStatus.PROGRESS) {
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
            int playerId = currentPlayerId.get();
            Action action = new RollDice(mediator, playerId);
            if (manualD1 != null && manualD2 != null) {
                ((RollDice) action).setManualRoll(manualD1, manualD2);
            }
            Map<Integer, ActionResponse> responses = action.execute();

            ActionResponse myResponse = responses.get(playerId);
            if (myResponse != null && myResponse.getSuccess()) {
                AudioManager.getInstance().playSfx("/audio/dice-sfx.mp3");
                Dice dice = mediator.getGameState().getDice();
                int d1 = dice.getD1();
                int d2 = dice.getD2();

                if (d1 <= 0 || d2 <= 0) {
                    int total = 7;
                    String msg = myResponse.getMessage();
                    if (msg != null && msg.contains("was rolled")) {
                        try {
                            String numStr = msg.split(" ")[0].trim();
                            total = Integer.parseInt(numStr);
                        } catch (Exception e) {
                        }
                    }
                    if (total == 7) {
                        d1 = 3;
                        d2 = 4;
                    } else {
                        d1 = total / 2;
                        d2 = total - d1;
                    }
                }

                diceResult1.set(d1);
                diceResult2.set(d2);
                syncFromMediator();
                logbookViewModel.addEntry("🎲 " + myResponse.getMessage());
            } else if (myResponse != null) {
                logbookViewModel.addEntry("❌ " + myResponse.getMessage());
            }
        } catch (IllegalArgumentException e) {
            logbookViewModel.addEntry("❌ " + e.getMessage());
        }
    }

    public void buildPost(String vertexId) {
        if (isDummyMode) {
            logbookViewModel.addEntry("🏠 Post built at " + vertexId + " (dummy)");
            AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
            return;
        }

        try {
            Action action = new BuildPost(mediator, currentPlayerId.get(), vertexId);
            Map<Integer, ActionResponse> responses = action.execute();

            ActionResponse myResponse = responses.get(currentPlayerId.get());
            if (myResponse != null && myResponse.getSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                syncFromMediator();
                logbookViewModel.addEntry("🏠 " + myResponse.getMessage());
            } else if (myResponse != null) {
                logbookViewModel.addEntry("❌ " + myResponse.getMessage());
            }
        } catch (IllegalArgumentException e) {
            logbookViewModel.addEntry("❌ " + e.getMessage());
        }

        interactionMode.set(BoardInteractionMode.IDLE);
    }

    public void buildLab(String vertexId) {
        if (isDummyMode) {
            logbookViewModel.addEntry("🔬 Lab built at " + vertexId + " (dummy)");
            AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
            return;
        }

        try {
            Action action = new BuildLab(mediator, currentPlayerId.get(), vertexId);
            Map<Integer, ActionResponse> responses = action.execute();

            ActionResponse myResponse = responses.get(currentPlayerId.get());
            if (myResponse != null && myResponse.getSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                syncFromMediator();
                logbookViewModel.addEntry("🔬 " + myResponse.getMessage());
            } else if (myResponse != null) {
                logbookViewModel.addEntry("❌ " + myResponse.getMessage());
            }
        } catch (IllegalArgumentException e) {
            logbookViewModel.addEntry("❌ " + e.getMessage());
        }

        interactionMode.set(BoardInteractionMode.IDLE);
    }

    public void buildRoad(String startVertexId, String endVertexId) {
        if (isDummyMode) {
            logbookViewModel.addEntry("🛤 Road built (dummy)");
            AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
            return;
        }

        try {
            Action action = new BuildRoad(mediator, currentPlayerId.get(), startVertexId, endVertexId);
            Map<Integer, ActionResponse> responses = action.execute();

            ActionResponse myResponse = responses.get(currentPlayerId.get());
            if (myResponse != null && myResponse.getSuccess()) {
                AudioManager.getInstance().playSfx("/audio/build-sfx.MP3");
                syncFromMediator();
                logbookViewModel.addEntry("🛤 " + myResponse.getMessage());
            } else if (myResponse != null) {
                logbookViewModel.addEntry("❌ " + myResponse.getMessage());
            }
        } catch (IllegalArgumentException e) {
            logbookViewModel.addEntry("❌ " + e.getMessage());
        }

        interactionMode.set(BoardInteractionMode.IDLE);
    }

    public void setOnStealTargetsFound(java.util.function.Consumer<List<PlayerViewModel>> callback) {
        this.onStealTargetsFound = callback;
    }

    public void moveRobber(org.bananarepublic.core.board.Tile targetTile) {
        if (isDummyMode) {
            // Unset old nimon
            for (org.bananarepublic.core.board.Tile t : getBoard().getTiles().values()) {
                if (t.hasNimonUngu()) {
                    t.setNimonUngu(false);
                    break;
                }
            }
            // Set new nimon
            targetTile.setNimonUngu(true);
            logbookViewModel.addEntry("Moved Purple Nimon to tile " + targetTile.getNumber());

            // Find targets
            java.util.Set<Integer> targetIds = new java.util.HashSet<>();
            for (org.bananarepublic.core.board.Vertex v : targetTile.getAdjacentVertices()) {
                if (v.getStructure() != null) {
                    int ownerId = v.getStructure().getOwner().getId();
                    if (ownerId != currentPlayerId.get()) {
                        targetIds.add(ownerId);
                    }
                }
            }

            List<PlayerViewModel> targets = new java.util.ArrayList<>();
            for (PlayerViewModel p : playerViewModels) {
                if (targetIds.contains(p.getPlayerId())) {
                    targets.add(p);
                }
            }

            if (targets.size() > 0 && onStealTargetsFound != null) {
                onStealTargetsFound.accept(targets);
            } else {
                interactionMode.set(BoardInteractionMode.IDLE);
            }
        } else {
            // Real backend action for MoveRobber
        }
    }

    public void stealFrom(int targetPlayerId) {
        if (isDummyMode) {
            logbookViewModel.addEntry("Stole a card from player ID: " + targetPlayerId);
        } else {
            // Real backend action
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
        mediator.startNextTurn();
        syncFromMediator(true);
    }

    public void declareVictory() {
        if (isDummyMode) {
            logbookViewModel.addEntry("🏆 Victory declared (dummy)");
        } else {
            logbookViewModel.addEntry("🏆 Victory declared!");
        }
        org.bananarepublic.viewmodel.AudioManager.getInstance().stopBgm();
        org.bananarepublic.viewmodel.AudioManager.getInstance().playSfx("/audio/victory-sfx.mp3");
        javafx.application.Platform.runLater(() ->
            org.bananarepublic.view.SceneRouter.getInstance().navigateTo(org.bananarepublic.view.SceneRouter.Screen.END_GAME)
        );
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

    public boolean canPlacePostAt(org.bananarepublic.core.board.Vertex vertex) {
        if (isDummyMode)
            return vertex.isEmpty();
        try {
            return vertex.canPlacePost(currentPlayerId.get());
        } catch (Exception e) {
            return false;
        }
    }

    public boolean canPlaceLabAt(org.bananarepublic.core.board.Vertex vertex) {
        if (isDummyMode)
            return vertex.getStructure() != null
                    && vertex.getStructure().getType() == org.bananarepublic.core.board.StructureType.POS_PANTAU;
        try {
            return vertex.canPlaceLab(currentPlayerId.get());
        } catch (Exception e) {
            return false;
        }
    }

    public boolean canPlaceRoadAt(org.bananarepublic.core.board.Edge edge) {
        if (isDummyMode)
            return edge.isEmpty();
        try {
            return edge.canPlaceRoad(currentPlayerId.get());
        } catch (Exception e) {
            return false;
        }
    }

    // ========== SYNC ==========

    /**
     * Re-reads all state from Mediator after any Action executes.
     * Called after every successful Action.execute().
     * Thread-safe JavaFX update via Platform.runLater.
     * Starts timer if turn change occurs.
     */
    private void syncFromMediator(boolean isTurnChange) {
        if (mediator == null)
            return;

        Platform.runLater(() -> {
            Player current = mediator.currentPlayer();
            if (current != null) {
                boolean turnChanged = (currentPlayerId.get() != current.getId());
                currentPlayerName.set(current.getName());
                currentPlayerId.set(current.getId());
                updateBuildPermissions(current);

                if (isTurnChange || turnChanged) {
                    timer.stop();
                    if (mediator.getGameStatus() == Mediator.GameStatus.PROGRESS) {
                        timer.start();
                    }
                    logbookViewModel.addEntry("⏭ " + current.getName() + "'s turn");
                }
            }

            for (PlayerViewModel pvm : playerViewModels) {
                pvm.updateFromCore();
                Player p = mediator.getPlayerByID(pvm.getPlayerId());
                if (p != null) {
                    pvm.setHasLongestRoad(mediator.hasLongestRoad(p.getId()));
                    pvm.setHasLargestArmy(mediator.hasLargestArmy(p.getId()));
                }
            }

            Bank bank = mediator.getBank();
            if (bank instanceof FiniteBank) {
                FiniteBank fb = (FiniteBank) bank;
                for (ResourceType r : ResourceType.values()) {
                    bankViewModel.setCount(r, fb.getAvailableSupply(r));
                }
            }

            Player winner = mediator.getWinner();
            canDeclareVictory.set(winner != null && winner.getId() == currentPlayerId.get());
        });
    }

    private void syncFromMediator() {
        syncFromMediator(false);
    }

    private void updateBuildPermissions(Player player) {
        canBuildRoad.set(player.canBuildRoad() && player.numRoads() > 0);
        canBuildPost.set(player.canBuildPost() && player.numPosts() > 0);
        canBuildLab.set(player.canBuildLab() && player.numLabs() > 0);
        canBuyDevCard.set(player.canBuyDevelopmentCard());
    }

    // ========== GameEventListener ==========

    @Override
    public void onNotify(String actionId, int playerID, boolean success, String message) {
        Platform.runLater(() -> {
            if (success) {
                syncFromMediator(actionId.equals("rollDice") || actionId.equals("endTurn"));
            }
            logbookViewModel.addEntry(message);
        });
    }

    // ========== PROPERTY GETTERS (for View binding) ==========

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

    public PlayerViewModel getActivePlayer() {
        for (PlayerViewModel pvm : playerViewModels) {
            if (pvm.getPlayerId() == currentPlayerId.get()) {
                return pvm;
            }
        }
        return null;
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

    public Board getBoard() {
        if (mediator != null)
            return mediator.getBoard();
        return dummyBoard;
    }
}
