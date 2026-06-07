package org.bananarepublic.core.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.plugin.bot.BotGameView;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.engine.GameEngineView;
import org.bananarepublic.api.domain.GameSetup;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.player.DefaultBank;
import org.bananarepublic.core.card.SpecialCard;
import org.bananarepublic.core.setup.Setup;
import org.bananarepublic.core.setup.StartingOrderResolver;

/**
 * Mutable state holder shared by the core engine services and read-only plugin
 * views.
 */
public class GameData implements GameEngineView, BotGameView {
    /**
     * The board.
     */
    private final DefaultBoard board;
    /**
     * The players.
     */
    private final List<Player> players;
    /**
     * The bank.
     */
    private final Bank bank;
    /**
     * The card deck.
     */
    private final List<DevelopmentCard> cardDeck;
    /**
     * The random.
     */
    private final Random random;

    /**
     * The longest road card.
     */
    private final SpecialCard longestRoadCard = new SpecialCard(SpecialCard.Type.LONGEST_ROAD);
    /**
     * The largest army card.
     */
    private final SpecialCard largestArmyCard = new SpecialCard(SpecialCard.Type.LARGEST_ARMY);
    /**
     * The longest road holder.
     */
    private Player longestRoadHolder = null;
    /**
     * The largest army holder.
     */
    private Player largestArmyHolder = null;

    /**
     * The current player index.
     */
    private int currentPlayerIndex = 0;
    /**
     * The turn counter.
     */
    private int turnCounter = 0;
    /**
     * The game over.
     */
    private boolean gameOver = false;
    /**
     * The last dice result.
     */
    private DiceResult lastDiceResult = new DiceResult(0, 0);

    /**
     * The setup.
     */
    private Setup setup = null;
    /**
     * The bought this turn.
     */
    private final List<DevelopmentCard> boughtThisTurn = new ArrayList<>();
    /**
     * The played dev card this turn.
     */
    private boolean playedDevCardThisTurn = false;
    /**
     * The rolled this turn.
     */
    private boolean rolledThisTurn = false;
    /**
     * The starting roll history.
     */
    private List<StartingOrderResolver.PlayerRoll> startingRollHistory = List.of();

    /**
     * Constructs a new GameData.
     *
     * @param initializer the initializer
     */
    GameData(GameSetup initializer) {
        this(initializer, new Random());
    }

    /**
     * Constructs a new GameData with a supplied random source.
     *
     * @param initializer the initializer
     * @param random      random source for dice rolls and deck shuffling
     */
    GameData(GameSetup initializer, Random random) {
        this.board = new DefaultBoard(initializer.setupBoardGenerator());
        this.bank = new DefaultBank();
        this.cardDeck = new ArrayList<>(initializer.setupDevelopmentCards());
        this.random = random;
        StartingOrderResolver.Result order = StartingOrderResolver.resolve(
                initializer.setupPlayers(this.board),
                this.random);
        this.players = new ArrayList<>(order.playersInOrder());
        this.startingRollHistory = order.rollHistory();
        initializeSetupOrder();
    }

    /**
     * Constructs a new GameData.
     *
     * @param board   the board
     * @param players the players
     * @param bank    the bank
     * @param deck    the deck
     */
    GameData(DefaultBoard board, List<Player> players, DefaultBank bank, List<DevelopmentCard> deck) {
        this.board = board;
        this.players = new ArrayList<>(players);
        this.bank = bank;
        this.cardDeck = new ArrayList<>(deck);
        this.random = new Random();
    }

    /**
     * Returns the background dice rolls used to determine setup turn order.
     *
     * @return starting roll history
     */
    public List<StartingOrderResolver.PlayerRoll> getStartingRollHistory() {
        return startingRollHistory;
    }

    /**
     * Initialize setup order.
     */
    private void initializeSetupOrder() {
        if (players.isEmpty()) {
            return;
        }
        List<Integer> order = new ArrayList<>();
        for (Player player : players) {
            order.add(player.getId());
        }
        for (int i = players.size() - 1; i >= 0; i--) {
            order.add(players.get(i).getId());
        }
        setup = new Setup(order);
        int firstId = setup.getCurrentPlayerID();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getId() == firstId) {
                currentPlayerIndex = i;
                break;
            }
        }
    }

    /**
     * Restore turn state.
     *
     * @param currentPlayerIndex the current player index
     * @param dice               the dice
     * @param markGameOver       the mark game over
     */
    public void restoreTurnState(int currentPlayerIndex, DiceResult dice, boolean markGameOver) {
        if (currentPlayerIndex >= 0 && currentPlayerIndex < players.size()) {
            this.currentPlayerIndex = currentPlayerIndex;
            for (int i = 0; i < players.size(); i++) {
                players.get(i).setActive(i == currentPlayerIndex);
            }
        }
        this.lastDiceResult = dice;
        this.rolledThisTurn = dice != null && dice.total() > 0;
        this.gameOver = markGameOver;
    }

    /**
     * Restore award holders.
     *
     * @param longestRoad the longest road
     * @param largestArmy the largest army
     */
    public void restoreAwardHolders(Player longestRoad, Player largestArmy) {
        if (longestRoadHolder != null) {
            longestRoadHolder.removeCard(longestRoadCard);
        }
        if (largestArmyHolder != null) {
            largestArmyHolder.removeCard(largestArmyCard);
        }
        longestRoadHolder = longestRoad;
        largestArmyHolder = largestArmy;
        if (longestRoadHolder != null) {
            longestRoadHolder.addCard(longestRoadCard);
        }
        if (largestArmyHolder != null) {
            largestArmyHolder.addCard(largestArmyCard);
        }
    }

    /**
     * Returns the concrete board used by core services that need implementation
     * helpers beyond the public board API.
     *
     * @return concrete game board
     */
    public DefaultBoard getConcreteBoard() {
        return board;
    }

    /**
     * Returns players in turn-order storage order.
     *
     * @return mutable player list used by engine services
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Returns all players for public engine/plugin views.
     *
     * @return players in current engine order
     */
    @Override
    public List<Player> getAllPlayers() {
        return players;
    }

    /**
     * Returns the finite resource bank.
     *
     * @return bank state
     */
    @Override
    public Bank getBank() {
        return bank;
    }

    /**
     * Returns the mutable development-card deck used by save/restore and card
     * services.
     *
     * @return development-card deck
     */
    public List<DevelopmentCard> getCardDeck() {
        return cardDeck;
    }

    /**
     * Returns the development-card deck through the plugin-facing view contract.
     *
     * @return development-card deck
     */
    @Override
    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return cardDeck;
    }

    /**
     * Returns the board through the public board API.
     *
     * @return game board
     */
    @Override
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the active player for the current turn.
     *
     * @return current player
     */
    @Override
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    /**
     * Finds a player by stable player id.
     *
     * @param id player id
     * @return matching player, if present
     */
    @Override
    public Optional<Player> getPlayerById(int id) {
        return players.stream().filter(player -> player.getId() == id).findFirst();
    }

    /**
     * Returns the last dice result visible to plugins and UI.
     *
     * @return last dice result
     */
    @Override
    public DiceResult getDiceResult() {
        return lastDiceResult;
    }

    /**
     * Reports whether the active player is in the trade/build phase.
     *
     * @return {@code true} after rolling dice in a non-setup, non-ended game
     */
    @Override
    public boolean isTradePhase() {
        return rolledThisTurn && !isSetupPhase() && !isGameOver();
    }

    /**
     * Returns the current Longest Road holder.
     *
     * @return Longest Road holder, if any
     */
    @Override
    public Optional<Player> getLongestRoadHolder() {
        return Optional.ofNullable(longestRoadHolder);
    }

    /**
     * Returns the current Largest Army holder.
     *
     * @return Largest Army holder, if any
     */
    @Override
    public Optional<Player> getLargestArmyHolder() {
        return Optional.ofNullable(largestArmyHolder);
    }

    /**
     * Returns the active player's index in the player list.
     *
     * @return current player index
     */
    @Override
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    /**
     * Updates the active player index during turn progression or save restore.
     *
     * @param index player-list index to make active
     */
    public void setCurrentPlayerIndex(int index) {
        this.currentPlayerIndex = index;
    }

    /**
     * Returns the number of main-phase turns that have started.
     *
     * @return turn counter
     */
    @Override
    public int getTurnCounter() {
        return turnCounter;
    }

    /**
     * Restores or adjusts the main-phase turn counter.
     *
     * @param counter new turn counter value
     */
    public void setTurnCounter(int counter) {
        this.turnCounter = counter;
    }

    /**
     * Reports whether the game has been marked as finished.
     *
     * @return {@code true} when no more turns should be processed
     */
    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Marks or clears the finished-game state.
     *
     * @param gameOver whether the game is finished
     */
    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    /**
     * Returns the last dice result stored by the production service.
     *
     * @return last dice result
     */
    public DiceResult getLastDiceResult() {
        return lastDiceResult;
    }

    /**
     * Stores the latest dice result.
     *
     * @param result dice result to store
     */
    public void setLastDiceResult(DiceResult result) {
        this.lastDiceResult = result;
    }

    /**
     * Returns setup-phase state, or {@code null} after setup is complete.
     *
     * @return setup state
     */
    public Setup getSetup() {
        return setup;
    }

    /**
     * Restores or replaces setup-phase state.
     *
     * @param setup setup state to store
     */
    public void setSetup(Setup setup) {
        this.setup = setup;
    }

    /**
     * Returns cards bought this turn so they can be blocked from immediate play.
     *
     * @return cards bought during the current turn
     */
    public List<DevelopmentCard> getBoughtThisTurn() {
        return boughtThisTurn;
    }

    /**
     * Reports whether the active player has already played a development card this
     * turn.
     *
     * @return {@code true} if a development card has been played this turn
     */
    public boolean isPlayedDevCardThisTurn() {
        return playedDevCardThisTurn;
    }

    /**
     * Updates the one-development-card-per-turn flag.
     *
     * @param played whether a development card has been played this turn
     */
    public void setPlayedDevCardThisTurn(boolean played) {
        this.playedDevCardThisTurn = played;
    }

    /**
     * Returns the Longest Road holder without wrapping it in an {@link Optional}.
     *
     * @return Longest Road holder, or {@code null}
     */
    public Player getRawLongestRoadHolder() {
        return longestRoadHolder;
    }

    /**
     * Sets the Longest Road holder reference used by achievement restore logic.
     *
     * @param player new Longest Road holder, or {@code null}
     */
    public void setRawLongestRoadHolder(Player player) {
        this.longestRoadHolder = player;
    }

    /**
     * Returns the Largest Army holder without wrapping it in an {@link Optional}.
     *
     * @return Largest Army holder, or {@code null}
     */
    public Player getRawLargestArmyHolder() {
        return largestArmyHolder;
    }

    /**
     * Sets the Largest Army holder reference used by achievement restore logic.
     *
     * @param player new Largest Army holder, or {@code null}
     */
    public void setRawLargestArmyHolder(Player player) {
        this.largestArmyHolder = player;
    }

    /**
     * Returns the shared Longest Road special card instance.
     *
     * @return Longest Road card
     */
    public SpecialCard getLongestRoadCard() {
        return longestRoadCard;
    }

    /**
     * Returns the shared Largest Army special card instance.
     *
     * @return Largest Army card
     */
    public SpecialCard getLargestArmyCard() {
        return largestArmyCard;
    }

    /**
     * Returns the random source used for dice rolls and random stealing.
     *
     * @return engine random source
     */
    public Random getRandom() {
        return random;
    }

    /**
     * Updates whether the active player has rolled this turn.
     *
     * @param rolledThisTurn whether dice have been rolled this turn
     */
    public void setRolledThisTurn(boolean rolledThisTurn) {
        this.rolledThisTurn = rolledThisTurn;
    }

    /**
     * Reports whether setup placement is still in progress.
     *
     * @return {@code true} while setup order still has turns remaining
     */
    @Override
    public boolean isSetupPhase() {
        if (setup == null) {
            return false;
        }
        try {
            setup.getCurrentPlayerID();
            return true;
        } catch (UnsupportedOperationException e) {
            return false;
        }
    }

    /**
     * Returns the first player whose visible plus secret points reach the winning
     * threshold.
     *
     * @return winner, if any
     */
    @Override
    public Optional<Player> getWinner() {
        return players.stream()
                .filter(player -> player.getPublicPoints() + player.getSecretPoints() >= 10)
                .findFirst();
    }

    /**
     * Reports whether the current setup player has placed a post and still needs
     * to place the connected road.
     *
     * @return {@code true} when setup is waiting for a road placement
     */
    @Override
    public boolean hasPendingSetupRoad() {
        return isSetupPhase() && setup != null && setup.getLastBuiltPost() != null;
    }
}
