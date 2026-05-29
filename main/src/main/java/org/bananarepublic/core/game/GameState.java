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

    private final Board board;
    private final List<Player> players;
    private final Bank bank;
    private final Dice dice;
    private final List<DevelopmentCard> devCardDeck;
    
    private int currentPlayerIndex;
    private int currentTurn;
    private Player winner;

    /**
     * Default constructor initializing state with default components.
     */
    public GameState() {
        this.board = new Board();
        this.players = new ArrayList<>();
        this.bank = new FiniteBank();
        this.dice = new Dice();
        this.devCardDeck = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.currentTurn = 1;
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

    // Getters and Setters

    public Board getBoard() {
        return board;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Bank getBank() {
        return bank;
    }

    public Dice getDice() {
        return dice;
    }

    public List<DevelopmentCard> getDevCardDeck() {
        return devCardDeck;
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



    public Player getWinner() {
        return winner;
    }

    public void setWinner(Player winner) {
        this.winner = winner;
    }
}
