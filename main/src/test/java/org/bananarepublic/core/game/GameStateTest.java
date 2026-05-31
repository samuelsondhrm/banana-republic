package org.bananarepublic.core.game;

import org.bananarepublic.core.board.Board;
import org.bananarepublic.core.board.Tile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    private GameState gameState;
    private List<Player> testPlayers;

    @BeforeEach
    void setUp() {
        testPlayers = new ArrayList<>();
        testPlayers.add(new HumanPlayer("Player 1", 1, "red"));
        testPlayers.add(new HumanPlayer("Player 2", 2, "blue"));
        testPlayers.add(new HumanPlayer("Player 3", 3, "green"));
        gameState = new GameState(testPlayers);
    }

    @Test
    @DisplayName("GameState initializes correctly with players, board, bank, and deck")
    void testInitialization() {
        assertNotNull(gameState.getBoard());
        assertNotNull(gameState.getBank());
        assertNotNull(gameState.getDice());
        assertEquals(3, gameState.getPlayers().size());
        assertEquals(25, gameState.getDevCardDeck().size());
        assertEquals(1, gameState.getCurrentTurn());
        assertEquals("Player 1", gameState.getCurrentPlayer().getName());
        assertTrue(gameState.getCurrentPlayer().isActive());
    }

    @Test
    @DisplayName("addPlayer correctly appends players and sets first active")
    void testAddPlayer() {
        GameState emptyState = new GameState();
        assertNull(emptyState.getCurrentPlayer());

        Player p1 = new HumanPlayer("Solo", 99, "yellow");
        emptyState.addPlayer(p1);

        assertEquals(1, emptyState.getPlayers().size());
        assertEquals(p1, emptyState.getCurrentPlayer());
        assertTrue(p1.isActive());
    }

    @Test
    @DisplayName("verify mutable state getters and setters")
    void testSettersAndGetters() {
        gameState.setCurrentTurn(12);
        assertEquals(12, gameState.getCurrentTurn());

        gameState.setCurrentPlayerIndex(2);
        assertEquals(2, gameState.getCurrentPlayerIndex());
        assertEquals("Player 3", gameState.getCurrentPlayer().getName());

        Player p = testPlayers.get(1);
        gameState.setWinner(p);
        assertEquals(p, gameState.getWinner());
    }
}
