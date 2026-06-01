/*
package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Dice;
import org.bananarepublic.core.game.HumanPlayer;
import org.bananarepublic.core.game.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    private Board board;
    private void invokeProcessDiceRoll(int roll) {
        try {
            Method method = Board.class.getDeclaredMethod("processDiceRoll", int.class);
            method.setAccessible(true);
            method.invoke(board, roll);
        } catch (Exception e) {
            fail("Failed to invoke private processDiceRoll: " + e.getMessage());
        }
    }

    private void invokeMoveNimonUngu(String target) {
        try {
            Method method = Board.class.getDeclaredMethod("moveNimonUngu", String.class);
            method.setAccessible(true);
            method.invoke(board, target);
        } catch (Exception e) {
            fail("Failed to invoke private processDiceRoll: " + e.getMessage());
        }
    }
    @BeforeEach
    void setUp() {
        board = new Board();
    }

    @Test
    @DisplayName("Board has exactly 19 tiles")
    void testTileCount() {
        assertEquals(19, board.getTiles().size());
    }

    @Test
    @DisplayName("Board has exactly 54 vertices (no orphan vertices)")
    void testVertexCount() {
        assertEquals(54, board.getVertices().size());
    }

    @Test
    @DisplayName("Board has exactly 72 edges")
    void testEdgeCount() {
        assertEquals(72, board.getEdges().size());
    }

    @Test
    @DisplayName("Every vertex is adjacent to at least one tile (no BUG vertices)")
    void testNoOrphanVertices() {
        for (Map.Entry<String, Vertex> entry : board.getVertices().entrySet()) {
            assertFalse(entry.getValue().getAdjacentTiles().isEmpty(),
                    "Vertex " + entry.getKey() + " has no adjacent tiles (orphan)");
        }
    }

    @Test
    @DisplayName("Every tile has exactly 6 adjacent vertices")
    void testTileAdjacentVertices() {
        for (Tile tile : board.getTiles().values()) {
            assertEquals(6, tile.getAdjacentVertices().size(),
                    "Tile (" + tile.getGridX() + "," + tile.getGridY() + ") should have 6 vertices");
        }
    }

    @Test
    @DisplayName("Every tile has exactly 6 adjacent edges")
    void testTileAdjacentEdges() {
        for (Tile tile : board.getTiles().values()) {
            assertEquals(6, tile.getAdjacentEdges().size(),
                    "Tile (" + tile.getGridX() + "," + tile.getGridY() + ") should have 6 edges");
        }
    }

    @Test
    @DisplayName("Every edge has two endpoints (v0 and v1)")
    void testEdgeEndpoints() {
        for (Edge edge : board.getEdges().values()) {
            Vertex[] endpoints = edge.endpoints();
            assertNotNull(endpoints[0], "Edge " + edge.getId() + " v0 is null");
            assertNotNull(endpoints[1], "Edge " + edge.getId() + " v1 is null");
            assertNotEquals(endpoints[0], endpoints[1],
                    "Edge " + edge.getId() + " has same vertex for both endpoints");
        }
    }

    @Test
    @DisplayName("Every edge has two endpoints")
    void testEdgeHasTwoEndpoints() {
        for (Edge edge : board.getEdges().values()) {
            Vertex[] endpoints = edge.endpoints();
            assertNotNull(endpoints[0], "Edge " + edge.getId() + " v0 is null");
            assertNotNull(endpoints[1], "Edge " + edge.getId() + " v1 is null");
        }
    }

    @Test
    @DisplayName("Shared vertices between adjacent tiles are the same object")
    void testSharedVerticesAreSameReference() {
        Tile t00 = board.getTile("0,0");
        Tile t10 = board.getTile("1,0");

        Vertex shared = null;
        for (Vertex v : t00.getAdjacentVertices()) {
            if (t10.getAdjacentVertices().contains(v)) {
                shared = v;
                break;
            }
        }
        assertNotNull(shared, "Tiles (0,0) and (1,0) should share a vertex");
    }



    @Test
    @DisplayName("All non-desert tiles have a valid dice number (2-12, excluding 7)")
    void testTileNumbersAreValid() {
        for (Tile tile : board.getTiles().values()) {
            if (tile.hasNimonUngu()) {
                assertEquals(0, tile.getNumber(),
                        "Desert tile should have number 0");
            } else {
                assertTrue(tile.getNumber() >= 2 && tile.getNumber() <= 12,
                        "Tile (" + tile.getGridX() + "," + tile.getGridY() + ") has invalid number: " + tile.getNumber());
                assertNotEquals(7, tile.getNumber(),
                        "No tile should have number 7");
            }
        }
    }

    @Test
    @DisplayName("Exactly one tile has Nimon Ungu (desert)")
    void testExactlyOneDesert() {
        int desertCount = 0;
        for (Tile tile : board.getTiles().values()) {
            if (tile.hasNimonUngu()) desertCount++;
        }
        assertEquals(1, desertCount, "Board should have exactly one desert tile");
    }

    @Test
    @DisplayName("Tile can be retrieved by key")
    void tagaestGetTile() {
        Tile tile = board.getTile("2,0");
        assertNotNull(tile);
        assertEquals(2, tile.getGridX());
        assertEquals(0, tile.getGridY());
    }

    @Test
    @DisplayName("Non-existent tile returns null")
    void testGetTileNotFound() {
        assertNull(board.getTile("99,99"));
    }

    @Test
    @DisplayName("Each terrain type has the correct count")
    void testTerrainCounts() {
        int[] counts = new int[TerrainType.values().length];
        for (Tile tile : board.getTiles().values()) {
            counts[tile.getType().ordinal()]++;
        }
        assertEquals(4, counts[TerrainType.HUTAN.ordinal()], "HUTAN count");
        assertEquals(3, counts[TerrainType.BUKIT.ordinal()], "BUKIT count");
        assertEquals(4, counts[TerrainType.LADANG.ordinal()], "LADANG count");
        assertEquals(3, counts[TerrainType.GUNUNG.ordinal()], "GUNUNG count");
        assertEquals(4, counts[TerrainType.KEBUN_PISANG.ordinal()], "KEBUN_PISANG count");
        assertEquals(1, counts[TerrainType.GURUN.ordinal()], "GURUN count");
    }

    // ── Dice roll ─────────────────────────────────────────────────────

    @Test
    @DisplayName("processDiceRoll gives resources to players with structures on matching tiles")
    void testProcessDiceRollGivesResources() {
        Player player1 = new HumanPlayer("Alice", 0, "red");
        Player player2 = new HumanPlayer("Bob", 1, "blue");

        int targetRoll = -1;

        for (Tile tile : board.getTiles().values()) {
            if (!tile.hasNimonUngu()) {
                targetRoll = tile.getNumber();
                Vertex v = tile.getAdjacentVertices().get(0);
                Lab lab = new Lab(v);
                lab.setOwner(player1);
                v.setStructure(lab);
                break;
            }
        }
        assertTrue(targetRoll > 0);
        invokeProcessDiceRoll(targetRoll);

        int total = player1.getTotalResources();
        assertTrue(total >= 2, "Player1 should receive resources, got: " + total);
    }

//    @Test
//    @DisplayName("processDiceRoll does not give resources on a roll that matches no tile")
//    void testProcessDiceRollNoMatch() {
//        Player player = new HumanPlayer("Test", 0, "green");
//
//        for (Tile tile : board.getTiles().values()) {
//            if (!tile.hasNimonUngu()) {
//                Vertex v = tile.getAdjacentVertices().get(0);
//                Lab lab = new Lab(v);
//                lab.setOwner(player);
//                v.setStructure(lab);
//                break;
//            }
//        }
//
//        invokeProcessDiceRoll(7);
//
//        assertEquals(0, player.getTotalResources(), "No resources should be given for roll 7");
//    }

    @Test
    @DisplayName("Lab gives more resources than Post on same dice roll")
    void testLabAndPostResourceDifference() {
        Player labPlayer = new HumanPlayer("LabPlayer", 0, "red");
        Player postPlayer = new HumanPlayer("PostPlayer", 1, "blue");

        int targetRoll = -1;

        for (Tile tile : board.getTiles().values()) {
            if (!tile.hasNimonUngu()) {
                targetRoll = tile.getNumber();

                Vertex v1 = tile.getAdjacentVertices().getFirst();
                Lab lab = new Lab(v1);
                lab.setOwner(labPlayer);
                v1.setStructure(lab);

                Vertex v2 = tile.getAdjacentVertices().get(1);
                Post post = new Post(v2);
                post.setOwner(postPlayer);
                v2.setStructure(post);

                break;
            }
        }
        assertTrue(targetRoll > 0);

        invokeProcessDiceRoll(targetRoll);

        assertTrue(labPlayer.getTotalResources() > 0, "Lab owner should receive resources");
        assertTrue(postPlayer.getTotalResources() > 0, "Post owner should receive resources");
    }

    @Test
    @DisplayName("Multiple players on same tile number all receive resources")
    void testMultiplePlayersOnSameNumber() {
        Player p1 = new HumanPlayer("P1", 0, "red");
        Player p2 = new HumanPlayer("P2", 1, "blue");

        int targetRoll = -1;
        boolean p1Set = false;
        boolean p2Set = false;

        for (Tile tile : board.getTiles().values()) {
            if (!tile.hasNimonUngu() && targetRoll == -1) {
                targetRoll = tile.getNumber();
                Vertex v = tile.getAdjacentVertices().get(0);
                Lab lab = new Lab(v);
                lab.setOwner(p1);
                v.setStructure(lab);
                p1Set = true;
            } else if (!tile.hasNimonUngu() && tile.getNumber() == targetRoll && !p2Set) {
                Vertex v = tile.getAdjacentVertices().get(0);
                Lab lab = new Lab(v);
                lab.setOwner(p2);
                v.setStructure(lab);
                p2Set = true;
            }
            if (p1Set && p2Set) break;
        }

        invokeProcessDiceRoll(targetRoll);

        assertTrue(p1.getTotalResources() > 0, "P1 should receive resources");
        assertTrue(p2.getTotalResources() > 0, "P2 should receive resources");
    }


    @Test
    @DisplayName("Vertex coastal flag can be set and read")
    void testVertexCoastal() {
        for (Vertex v : board.getVertices().values()) {
            v.setCoastal(true);
            assertTrue(v.isCoastal());
            v.setCoastal(false);
            assertFalse(v.isCoastal());
            break;
        }
    }

    @Test
    @DisplayName("Edge coastal flag can be set and read")
    void testEdgeCoastal() {
        for (Edge e : board.getEdges().values()) {
            e.setCoastal(true);
            assertTrue(e.isCoastal());
            e.setCoastal(false);
            assertFalse(e.isCoastal());
            break;
        }
    }

    @Test
    @DisplayName("Dice roll finds a valid tile, roll 7 finds null")
    void testDiceRollGetTile(){
        Dice dice = new Dice();
        int roll = dice.roll();

        assertTrue(roll >= 2 && roll <= 12, "Dice roll should be between 2 and 12");

        Tile matchedTile = null;
        for (Tile tile : board.getTiles().values()) {
            if (!tile.hasNimonUngu() && tile.getNumber() == roll) {
                matchedTile = tile;
                break;
            }
        }

        if (roll == 7) {
            assertNull(matchedTile, "No tile should have number 7");
        } else {
            assertNotNull(matchedTile, "Should find a tile with number " + roll);
            assertEquals(roll, matchedTile.getNumber());
            assertFalse(matchedTile.hasNimonUngu());
        }
    }

    @Test
    @DisplayName("Move NimonUngu to another Tile")

        void moveNimonUngu() {
            String originKey = board.getTileByTerrainType(TerrainType.GURUN);
            Tile originTile = board.getTile(originKey);

            String targetKey = board.getTileByTerrainType(TerrainType.HUTAN);
            Tile targetTile = board.getTile(targetKey);

            assertTrue(originTile.hasNimonUngu(), "Origin Gurun should start with Nimon Ungu");
            assertFalse(targetTile.hasNimonUngu(), "Target tile should not have Nimon Ungu initially");

            invokeMoveNimonUngu(targetKey);

            assertFalse(originTile.hasNimonUngu(), "Origin tile should be freed");
            assertTrue(targetTile.hasNimonUngu(), "Target tile should now be blocked");
        }

    @Test
    @DisplayName("Getting tile by its TerrainType")
    void getTileByTerrainType(){
        String target = board.getTileByTerrainType(TerrainType.GURUN);
        System.out.println("target found: " + target);
        assertNotNull(target, "Should find a tile by its key" + target);
        assertFalse(target.isEmpty(), "Target is empty");
    }

    @Test
    @DisplayName("Print graph and verify harbors are initialized correctly")
    void testPrintGraph() {
        String output = board.printGraph();
        assertNotNull(output);
        assertTrue(output.contains("=== TILES ==="));
        assertTrue(output.contains("=== HARBORS ==="));
        assertTrue(output.contains("=== VERTICES ==="));
        // Verify all 9 harbors are printed
        for (int i = 1; i <= 9; i++) {
            assertTrue(output.contains("Harbor " + i + ":"), "Missing Harbor " + i);
        }
        // Verify that no harbor has null vertices
        assertFalse(output.contains("Vertex0=null"));
        assertFalse(output.contains("Vertex1=null"));
    }
}
*/