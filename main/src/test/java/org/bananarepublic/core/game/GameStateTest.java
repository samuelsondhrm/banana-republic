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
        assertEquals(GameState.Phase.SETUP, gameState.getPhase());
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
    @DisplayName("nextTurn advances active player index and increments turn count")
    void testNextTurn() {
        Player p1 = testPlayers.get(0);
        Player p2 = testPlayers.get(1);
        Player p3 = testPlayers.get(2);

        assertTrue(p1.isActive());
        assertFalse(p2.isActive());

        gameState.nextTurn();

        assertEquals(2, gameState.getCurrentTurn());
        assertEquals(p2, gameState.getCurrentPlayer());
        assertFalse(p1.isActive());
        assertTrue(p2.isActive());
        assertEquals(GameState.Phase.ROLLING, gameState.getPhase());

        gameState.nextTurn();
        assertEquals(3, gameState.getCurrentTurn());
        assertEquals(p3, gameState.getCurrentPlayer());

        gameState.nextTurn();
        assertEquals(4, gameState.getCurrentTurn());
        assertEquals(p1, gameState.getCurrentPlayer());
    }

    @Test
    @DisplayName("rollDiceManual sets correct value and triggers phase transition")
    void testRollDiceManualAction() {
        // Roll standard non-7 number (e.g. 6)
        int roll = gameState.rollDiceManual(3, 3);
        assertEquals(6, roll);
        assertEquals(6, gameState.getDice().getD1() + gameState.getDice().getD2());
        assertEquals(GameState.Phase.ACTION, gameState.getPhase());
    }

    @Test
    @DisplayName("rollDiceManual of 7 transitions to ROBBER phase")
    void testRollDiceManualRobber() {
        int roll = gameState.rollDiceManual(3, 4);
        assertEquals(7, roll);
        assertEquals(GameState.Phase.ROBBER, gameState.getPhase());
    }

    @Test
    @DisplayName("moveRobber relocates robber and transitions to ACTION")
    void testMoveRobber() {
        gameState.setPhase(GameState.Phase.ROBBER);
        
        // Find desert tile
        String desertKey = gameState.getBoard().getTileByTerrainType(org.bananarepublic.core.board.TerrainType.GURUN);
        assertNotNull(desertKey);
        
        // Target tile is different from desert
        String targetKey = "2,0"; // center tile
        assertNotEquals(desertKey, targetKey);
        
        boolean success = gameState.moveRobber(targetKey);
        assertTrue(success);
        assertTrue(gameState.getBoard().getTile(targetKey).hasNimonUngu());
        assertFalse(gameState.getBoard().getTile(desertKey).hasNimonUngu());
        assertEquals(GameState.Phase.ACTION, gameState.getPhase());
    }

    @Test
    @DisplayName("buyDevelopmentCard handles transactions and draws card correctly")
    void testBuyDevelopmentCard() {
        Player player = gameState.getCurrentPlayer();
        // Give resources to buy (Gandum: 1, Bijih: 1, Pisang: 1)
        player.addResource(ResourceType.GANDUM, 1);
        player.addResource(ResourceType.BIJIH, 1);
        player.addResource(ResourceType.PISANG, 1);

        int initialGandum = player.getResources(ResourceType.GANDUM);
        int initialBijih = player.getResources(ResourceType.BIJIH);
        int initialPisang = player.getResources(ResourceType.PISANG);
        
        DevelopmentCard card = gameState.buyDevelopmentCard(player);
        assertNotNull(card);
        assertEquals(initialGandum - 1, player.getResources(ResourceType.GANDUM));
        assertEquals(initialBijih - 1, player.getResources(ResourceType.BIJIH));
        assertEquals(initialPisang - 1, player.getResources(ResourceType.PISANG));
        assertEquals(1, player.getNumDevelopmentCards());
        assertEquals(24, gameState.getDevCardDeck().size());
    }

    @Test
    @DisplayName("buyDevelopmentCard throws exception when player cannot afford")
    void testBuyDevelopmentCardCannotAfford() {
        Player player = gameState.getCurrentPlayer();
        player.removeResource(ResourceType.GANDUM, player.getResources(ResourceType.GANDUM));
        player.removeResource(ResourceType.BIJIH, player.getResources(ResourceType.BIJIH));
        player.removeResource(ResourceType.PISANG, player.getResources(ResourceType.PISANG));

        assertThrows(IllegalStateException.class, () -> gameState.buyDevelopmentCard(player));
    }

    @Test
    @DisplayName("checkWinner evaluates winning condition correctly")
    void testCheckWinner() {
        Player player = gameState.getCurrentPlayer();
        assertFalse(gameState.checkWinner(10));
        assertEquals(GameState.Phase.SETUP, gameState.getPhase());
        assertNull(gameState.getWinner());

        // Increment player VP
        player.addDevelopmentCard(DevelopmentCard.PRESTASI); // Prestasi card increments VP in HumanPlayer
        player.addDevelopmentCard(DevelopmentCard.PRESTASI);
        
        // HumanPlayer increments VP by 1 on PRESTASI dev card addition.
        // HumanPlayer initially has 0 VP + 2 prestasis = 2 VP
        assertTrue(gameState.checkWinner(2));
        assertEquals(player, gameState.getWinner());
        assertEquals(GameState.Phase.FINISHED, gameState.getPhase());
    }
}
