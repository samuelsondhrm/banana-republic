package org.bananarepublic.core.game;

import org.bananarepublic.core.board.Board;
import org.bananarepublic.core.board.Tile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * GameState represents the central state of the game, managing players,
 */
public class GameState {

    /**
     * Enum representing the phases of a player's turn.
     */
    public enum Phase {
        SETUP,
        ROLLING,
        ACTION,
        ROBBER,
        FINISHED
    }

    private final Board board;
    private final List<Player> players;
    private final Bank bank;
    private final Dice dice;
    private final List<DevelopmentCard> devCardDeck;
    
    private int currentPlayerIndex;
    private int currentTurn;
    private Phase phase;
    private Player winner;

    /**
     * Default constructor initializing state with default components and setup phase.
     */
    public GameState() {
        this.board = new Board();
        this.players = new ArrayList<>();
        this.bank = new FiniteBank();
        this.dice = new Dice();
        this.devCardDeck = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.currentTurn = 1;
        this.phase = Phase.SETUP;
        this.winner = null;

        initializeDevCardDeck();
    }

    /**
     * Constructor initializing state with a predefined list of players.
     * @param players the list of players to add
     */
    public GameState(List<Player> players) {
        this();
        if (players != null) {
            this.players.addAll(players);
            if (!this.players.isEmpty()) {
                this.players.getFirst().setActive(true);
            }
        }
    }

    /**
     * Populates the development card deck with Catan distribution:
     * 14 Knights (PENJAGA), 6 Progress (PROGRESS), and 5 Victory Points (PRESTASI).
     */
    private void initializeDevCardDeck() {
        for (int i = 0; i < 14; i++) {
            devCardDeck.add(DevelopmentCard.PENJAGA);
        }
        for (int i = 0; i < 6; i++) {
            devCardDeck.add(DevelopmentCard.PROGRESS);
        }
        for (int i = 0; i < 5; i++) {
            devCardDeck.add(DevelopmentCard.PRESTASI);
        }
        Collections.shuffle(devCardDeck);
    }

    /**
     * Gets the player whose turn it currently is.
     * @return the active Player, or null if no players exist
     */
    public Player getCurrentPlayer() {
        if (players.isEmpty()) {
            return null;
        }
        return players.get(currentPlayerIndex);
    }

    /**
     * Appends a player to the list of participants.
     * @param player the Player to add
     */
    public void addPlayer(Player player) {
        if (player != null && !players.contains(player)) {
            players.add(player);
            if (players.size() == 1) {
                player.setActive(true);
            }
        }
    }

    /**
     * Advances the turn to the next player in the list.
     * Sets the previous player's active flag to false, the next player's to true,
     * increments the turn number, and transitions the phase to ROLLING.
     */
    public void nextTurn() {
        if (players.isEmpty()) {
            return;
        }

        Player current = getCurrentPlayer();
        if (current != null) {
            current.setActive(false);
        }

        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        currentTurn++;

        Player next = getCurrentPlayer();
        if (next != null) {
            next.setActive(true);
        }

        if (phase != Phase.FINISHED) {
            phase = Phase.ROLLING;
        }
    }

    /**
     * Rolls the dice randomly, distributes resources on the board,
     * and transitions the phase to ACTION (or ROBBER if 7 is rolled).
     * @return the rolled value sum
     */
    public int rollDice() {
        int roll = dice.roll();
        handleRollResult(roll);
        return roll;
    }

    /**
     * Manually rolls/sets the dice, distributes resources on the board,
     * and transitions the phase to ACTION (or ROBBER if 7 is rolled).
     * @param d1 first die value
     * @param d2 second die value
     * @return the rolled value sum
     */
    public int rollDiceManual(int d1, int d2) {
        int roll = dice.rollDiceManual(d1, d2);
        handleRollResult(roll);
        return roll;
    }

    private void handleRollResult(int roll) {
        if (roll == 7) {
            phase = Phase.ROBBER;
        } else {
            board.processDiceRoll(roll);
            phase = Phase.ACTION;
        }
    }

    /**
     * Relocates the robber (Nimon Ungu) on the board and transitions
     * the phase back to ACTION.
     * @param tileKey the key of the target tile
     * @return true if movement succeeded
     */
    public boolean moveRobber(String tileKey) {
        boolean success = board.moveNimonUngu(tileKey);
        if (success) {
            phase = Phase.ACTION;
        }
        return success;
    }

    /**
     * Buys a development card for a player. Deducts cost resources, returns them
     * to the bank supply, draws a card from the deck, and adds it to the player's inventory.
     * @param player the Player purchasing the card
     * @return the drawn DevelopmentCard
     * @throws IllegalStateException if deck is empty or player cannot afford
     */
    public DevelopmentCard buyDevelopmentCard(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        if (!player.canBuyDevelopmentCard()) {
            throw new IllegalStateException("Player does not have enough resources to buy a development card");
        }
        if (devCardDeck.isEmpty()) {
            throw new IllegalStateException("No development cards remaining in the deck");
        }

        // Deduct player resources
        player.buyDevelopmentCard();

        // Return resources to bank supply
        for (Map.Entry<ResourceType, Integer> cost : Settings.DEV_COST.entrySet()) {
            bank.discardResource(cost.getKey(), cost.getValue());
        }

        // Draw card and add to player
        DevelopmentCard card = devCardDeck.removeFirst();
        player.addDevelopmentCard(card);

        return card;
    }

    /**
     * Checks if the active player has won the game by reaching target victory points.
     * Transitions the phase to FINISHED and sets the winner.
     * @param targetVP target victory points to win (usually 10)
     * @return true if there is a winner
     */
    public boolean checkWinner(int targetVP) {
        Player current = getCurrentPlayer();
        if (current != null && current.numVictoryPoints() >= targetVP) {
            this.winner = current;
            this.phase = Phase.FINISHED;
            return true;
        }
        return false;
    }

    // Getters and Setters

    public Board getBoard() {
        return board;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Bank getBank() {
        return bank;
    }

    public Dice getDice() {
        return dice;
    }

    public List<DevelopmentCard> getDevCardDeck() {
        return Collections.unmodifiableList(devCardDeck);
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int index) {
        if (index >= 0 && index < players.size()) {
            this.currentPlayerIndex = index;
        }
    }

    public int getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(int turn) {
        this.currentTurn = turn;
    }

    public Phase getPhase() {
        return phase;
    }

    public void setPhase(Phase phase) {
        this.phase = phase;
    }

    public Player getWinner() {
        return winner;
    }
}
