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

/**
 * GameData represents the Game data class.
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
     * Constructs a new GameData.
     *
     * @param initializer the initializer
     */
    GameData(GameSetup initializer) {
        this.board = new DefaultBoard(initializer.setupBoardGenerator());
        this.players = new ArrayList<>(initializer.setupPlayers(this.board));
        this.bank = new DefaultBank();
        this.cardDeck = new ArrayList<>(initializer.setupDevelopmentCards());
        this.random = new Random();
        initializeSetupOrder();
    }

    /**
     * Constructs a new GameData.
     *
     * @param board the board
     * @param players the players
     * @param bank the bank
     * @param deck the deck
     */
    GameData(DefaultBoard board, List<Player> players, DefaultBank bank, List<DevelopmentCard> deck) {
        this.board = board;
        this.players = new ArrayList<>(players);
        this.bank = bank;
        this.cardDeck = new ArrayList<>(deck);
        this.random = new Random();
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
     * @param dice the dice
     * @param markGameOver the mark game over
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
     * Gets the concrete board.
     *
     * @return the get concrete board value
     */
    public DefaultBoard getConcreteBoard() {
        return board;
    }

    /**
     * Gets the players.
     *
     * @return the get players value
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Gets the all players.
     *
     * @return the get all players value
     */
    @Override
    public List<Player> getAllPlayers() {
        return players;
    }

    /**
     * Gets the bank.
     *
     * @return the get bank value
     */
    @Override
    public Bank getBank() {
        return bank;
    }

    /**
     * Gets the card deck.
     *
     * @return the get card deck value
     */
    public List<DevelopmentCard> getCardDeck() {
        return cardDeck;
    }

    /**
     * Gets the development card deck.
     *
     * @return the get development card deck value
     */
    @Override
    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return cardDeck;
    }

    /**
     * Gets the board.
     *
     * @return the get board value
     */
    @Override
    public Board getBoard() {
        return board;
    }

    /**
     * Gets the current player.
     *
     * @return the get current player value
     */
    @Override
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    /**
     * Gets the player by id.
     *
     * @param id the id
     * @return the get player by id value
     */
    @Override
    public Optional<Player> getPlayerById(int id) {
        return players.stream().filter(player -> player.getId() == id).findFirst();
    }

    /**
     * Gets the dice result.
     *
     * @return the get dice result value
     */
    @Override
    public DiceResult getDiceResult() {
        return lastDiceResult;
    }

    /**
     * Checks if the trade phase.
     *
     * @return the is trade phase value
     */
    @Override
    public boolean isTradePhase() {
        return rolledThisTurn && !isSetupPhase() && !isGameOver();
    }

    /**
     * Gets the longest road holder.
     *
     * @return the get longest road holder value
     */
    @Override
    public Optional<Player> getLongestRoadHolder() {
        return Optional.ofNullable(longestRoadHolder);
    }

    /**
     * Gets the largest army holder.
     *
     * @return the get largest army holder value
     */
    @Override
    public Optional<Player> getLargestArmyHolder() {
        return Optional.ofNullable(largestArmyHolder);
    }

    /**
     * Gets the current player index.
     *
     * @return the get current player index value
     */
    @Override
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    /**
     * Sets the current player index.
     *
     * @param index the index
     */
    public void setCurrentPlayerIndex(int index) {
        this.currentPlayerIndex = index;
    }

    /**
     * Gets the turn counter.
     *
     * @return the get turn counter value
     */
    @Override
    public int getTurnCounter() {
        return turnCounter;
    }

    /**
     * Sets the turn counter.
     *
     * @param counter the counter
     */
    public void setTurnCounter(int counter) {
        this.turnCounter = counter;
    }

    /**
     * Checks if the game over.
     *
     * @return the is game over value
     */
    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Sets the game over.
     *
     * @param gameOver the game over
     */
    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    /**
     * Gets the last dice result.
     *
     * @return the get last dice result value
     */
    public DiceResult getLastDiceResult() {
        return lastDiceResult;
    }

    /**
     * Sets the last dice result.
     *
     * @param result the result
     */
    public void setLastDiceResult(DiceResult result) {
        this.lastDiceResult = result;
    }

    /**
     * Gets the setup.
     *
     * @return the get setup value
     */
    public Setup getSetup() {
        return setup;
    }

    /**
     * Sets the setup.
     *
     * @param setup the setup
     */
    public void setSetup(Setup setup) {
        this.setup = setup;
    }

    /**
     * Gets the bought this turn.
     *
     * @return the get bought this turn value
     */
    public List<DevelopmentCard> getBoughtThisTurn() {
        return boughtThisTurn;
    }

    /**
     * Checks if the played dev card this turn.
     *
     * @return the is played dev card this turn value
     */
    public boolean isPlayedDevCardThisTurn() {
        return playedDevCardThisTurn;
    }

    /**
     * Sets the played dev card this turn.
     *
     * @param played the played
     */
    public void setPlayedDevCardThisTurn(boolean played) {
        this.playedDevCardThisTurn = played;
    }

    /**
     * Gets the raw longest road holder.
     *
     * @return the get raw longest road holder value
     */
    public Player getRawLongestRoadHolder() {
        return longestRoadHolder;
    }

    /**
     * Sets the raw longest road holder.
     *
     * @param player the player
     */
    public void setRawLongestRoadHolder(Player player) {
        this.longestRoadHolder = player;
    }

    /**
     * Gets the raw largest army holder.
     *
     * @return the get raw largest army holder value
     */
    public Player getRawLargestArmyHolder() {
        return largestArmyHolder;
    }

    /**
     * Sets the raw largest army holder.
     *
     * @param player the player
     */
    public void setRawLargestArmyHolder(Player player) {
        this.largestArmyHolder = player;
    }

    /**
     * Gets the longest road card.
     *
     * @return the get longest road card value
     */
    public SpecialCard getLongestRoadCard() {
        return longestRoadCard;
    }

    /**
     * Gets the largest army card.
     *
     * @return the get largest army card value
     */
    public SpecialCard getLargestArmyCard() {
        return largestArmyCard;
    }

    /**
     * Gets the random.
     *
     * @return the get random value
     */
    public Random getRandom() {
        return random;
    }

    /**
     * Sets the rolled this turn.
     *
     * @param rolledThisTurn the rolled this turn
     */
    public void setRolledThisTurn(boolean rolledThisTurn) {
        this.rolledThisTurn = rolledThisTurn;
    }

    /**
     * Checks if the setup phase.
     *
     * @return the is setup phase value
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
     * Gets the winner.
     *
     * @return the get winner value
     */
    @Override
    public Optional<Player> getWinner() {
        return players.stream()
                .filter(player -> player.getPublicPoints() + player.getSecretPoints() >= 10)
                .findFirst();
    }

    /**
     * Checks if the pending setup road.
     *
     * @return the has pending setup road value
     */
    @Override
    public boolean hasPendingSetupRoad() {
        return isSetupPhase() && setup != null && setup.getLastBuiltPost() != null;
    }
}
