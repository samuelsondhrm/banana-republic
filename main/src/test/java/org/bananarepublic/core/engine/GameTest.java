package org.bananarepublic.core.engine;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.plugin.bot.BotTurnPlan;
import org.bananarepublic.api.plugin.bot.command.EndTurnCommand;
import org.bananarepublic.api.domain.GameSetup;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.plugin.bot.PlayerStrategy;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.api.plugin.bot.command.RollDiceCommand;
import org.bananarepublic.api.domain.Structure;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.player.DefaultBank;
import org.bananarepublic.core.player.DefaultPlayer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * GameTest represents the Game test class.
 */
class GameTest {

    /**
     * Production shortage skips only short resource when multiple players affected.
     */
    @Test
    void productionShortageSkipsOnlyShortResourceWhenMultiplePlayersAffected() {
        GameEngine game = newGame(3);
        DefaultBoard board = game.getConcreteBoard();
        List<Player> players = game.getPlayers();

        List<Tile> sameRollTiles = findTwoResourceTilesWithSameRoll(board);
        Tile shortTile = sameRollTiles.get(0);
        Tile unaffectedTile = sameRollTiles.get(1);
        ResourceType shortResource = shortTile.type().toResource();
        ResourceType unaffectedResource = unaffectedTile.type().toResource();

        placeStructure(board.getVertices(shortTile).get(0), players.get(0), Structure.Type.WATCH_TOWER);
        placeStructure(board.getVertices(shortTile).get(1), players.get(1), Structure.Type.WATCH_TOWER);
        Vertex unaffectedVertex = board.getVertices(unaffectedTile).stream()
                .filter(Vertex::isEmpty)
                .findFirst()
                .orElseThrow();
        placeStructure(unaffectedVertex, players.get(2), Structure.Type.WATCH_TOWER);

        setBankSupply(game, Map.of(shortResource, 1, unaffectedResource, 19));

        Response<Void> response = game.gatherResource(shortTile.number(), board);

        assertTrue(response.isSuccess());
        assertEquals(0, players.get(0).getResourceCount(shortResource));
        assertEquals(0, players.get(1).getResourceCount(shortResource));
        assertEquals(1, players.get(2).getResourceCount(unaffectedResource));
    }

    /**
     * Production shortage partially fills single affected player.
     */
    @Test
    void productionShortagePartiallyFillsSingleAffectedPlayer() {
        GameEngine game = newGame(1);
        DefaultBoard board = game.getConcreteBoard();
        Player player = game.getPlayers().getFirst();
        Tile tile = board.getTiles().stream()
                .filter(t -> t.type().toResource() != null)
                .findFirst()
                .orElseThrow();
        ResourceType resource = tile.type().toResource();

        placeStructure(board.getVertices(tile).getFirst(), player, Structure.Type.LABORATORY);
        setBankSupply(game, Map.of(resource, 1));

        Response<Void> response = game.gatherResource(tile.number(), board);

        assertTrue(response.isSuccess());
        assertEquals(1, player.getResourceCount(resource));
        assertEquals(0, game.getBank().getResourceCount(resource));
    }

    /**
     * Setup second post distribution does not overdraw bank.
     */
    @Test
    void setupSecondPostDistributionDoesNotOverdrawBank() {
        GameEngine game = newGame(1);
        DefaultBoard board = game.getConcreteBoard();
        Player player = game.getPlayers().getFirst();
        setBankSupply(game, Map.of());

        Vertex first = board.getVertices().stream().findFirst().orElseThrow();
        Vertex second = board.getVertices().stream()
                .filter(Vertex::isEmpty)
                .filter(v -> !v.equals(first))
                .filter(v -> board.getAdjacentVertices(v).stream().noneMatch(adjacent -> adjacent.equals(first)))
                .findFirst()
                .orElseThrow();

        assertTrue(game.buildWatchTower(player, board, first, game.getBank()).isSuccess());
        assertTrue(game.buildWatchTower(player, board, second, game.getBank()).isSuccess());
        assertEquals(0, player.getTotalResourceCount());
    }

    /**
     * Setup phase ends correctly without throwing NullPointerException and transitions to regular play.
     */
    @Test
    void setupEndDoesNotThrowNpe() {
        GameEngine game = newGame(4);
        DefaultBoard board = game.getConcreteBoard();

        for (int turn = 0; turn < 8; turn++) {
            Player currentPlayer = game.getCurrentPlayer();

            // Get valid vertex for watch tower
            List<Vertex> validVertices = new ArrayList<>(game.getValidPostPlacements(currentPlayer));
            assertFalse(validVertices.isEmpty());
            Vertex targetVertex = validVertices.get(0);

            // Build watch tower
            Response<Void> wtResponse = game.buildWatchTower(currentPlayer, board, targetVertex, game.getBank());
            assertTrue(wtResponse.isSuccess());

            // Get valid edge for road
            List<Edge> validEdges = new ArrayList<>(game.getValidRoadPlacements(currentPlayer));
            assertFalse(validEdges.isEmpty());
            Edge targetEdge = validEdges.get(0);

            // Build road
            Response<Void> roadResponse = game.buildRoad(currentPlayer, board, targetEdge, game.getBank());
            assertTrue(roadResponse.isSuccess());
        }

        // Verify the game transitions to main phase correctly
        assertFalse(game.isSetupPhase());
        assertEquals(1, game.getTurnCounter());
        assertEquals(0, game.getCurrentPlayerIndex());
    }

    /**
     * Victory point calculations and winner checks work correctly with secret points.
     */
    @Test
    void secretPointsAndWinnerCalculation() {
        GameEngine game = newGame(2);
        Player p1 = game.getPlayers().get(0);

        // Initially 0 public points (no structures) and 0 secret points
        assertEquals(0, p1.getPublicPoints());
        assertEquals(0, p1.getSecretPoints());
        assertFalse(game.getWinner().isPresent());

        // Add structures (1 watch tower = 1 point)
        Structure wt = new Structure(Structure.Type.WATCH_TOWER, p1, null);
        p1.addStructure(wt);
        assertEquals(1, p1.getPublicPoints());
        assertEquals(0, p1.getSecretPoints());

        // Add secret victory point card
        p1.addCard(org.bananarepublic.core.card.VictoryPointCard.INSTANCE);
        assertEquals(1, p1.getPublicPoints());
        assertEquals(1, p1.getSecretPoints());

        // Should not win yet (total is 2)
        assertFalse(game.getWinner().isPresent());

        // Bring total points to 10: 9 public points + 1 secret point
        for (int i = 0; i < 8; i++) {
            p1.addStructure(new Structure(Structure.Type.WATCH_TOWER, p1, null));
        }
        assertEquals(9, p1.getPublicPoints());
        assertEquals(1, p1.getSecretPoints());

        // P1 should now be the winner
        assertTrue(game.getWinner().isPresent());
        assertEquals(p1, game.getWinner().get());
    }

    /**
     * Purple nimon can only rob adjacent players.
     */
    @Test
    void purpleNimonCanOnlyRobAdjacentPlayers() {
        GameEngine game = newGame(3);
        DefaultBoard board = game.getConcreteBoard();
        Player robber = game.getPlayers().get(0);
        Player adjacent = game.getPlayers().get(1);
        Player farAway = game.getPlayers().get(2);
        Tile targetTile = board.getTiles().stream()
                .filter(t -> t.type().toResource() != null)
                .findFirst()
                .orElseThrow();

        assertTrue(game.movePurpleNimon(robber, board, targetTile.coordinate()).isSuccess());
        placeStructure(board.getVertices(targetTile).getFirst(), adjacent, Structure.Type.WATCH_TOWER);
        Vertex farVertex = board.getVertices().stream()
                .filter(Vertex::isEmpty)
                .filter(v -> !board.getVertices(targetTile).contains(v))
                .findFirst()
                .orElseThrow();
        placeStructure(farVertex, farAway, Structure.Type.WATCH_TOWER);
        adjacent.addResource(ResourceType.WOOD, 1);
        farAway.addResource(ResourceType.WOOD, 1);

        assertFalse(game.robPurpleNimon(robber, farAway).isSuccess());
        assertTrue(game.robPurpleNimon(robber, adjacent).isSuccess());
        assertEquals(1, robber.getResourceCount(ResourceType.WOOD));
    }

    /**
     * Domestic trade rejects degenerate offers.
     */
    @Test
    void domesticTradeRejectsDegenerateOffers() {
        GameEngine game = newGame(2);
        Player active = game.getPlayers().get(0);
        Player inactive = game.getPlayers().get(1);
        active.addResource(ResourceType.WOOD, 2);
        inactive.addResource(ResourceType.BRICK, 2);

        assertFalse(game.offerTrade(active, new TradeOffer(
                Map.of(ResourceType.WOOD, 1),
                Map.of(ResourceType.WOOD, 1))).isSuccess());
        assertFalse(game.offerTrade(active, new TradeOffer(
                Map.of(ResourceType.WOOD, -1),
                Map.of(ResourceType.BRICK, 1))).isSuccess());
        assertFalse(game.offerTrade(active, new TradeOffer(
                Map.of(),
                Map.of(ResourceType.BRICK, 1))).isSuccess());
        assertFalse(game.offerTrade(inactive, new TradeOffer(
                Map.of(ResourceType.BRICK, 1),
                Map.of(ResourceType.WOOD, 1))).isSuccess());
    }

    /**
     * Edge adjacency returns edges connected by endpoint.
     */
    @Test
    void edgeAdjacencyReturnsEdgesConnectedByEndpoint() {
        DefaultBoard board = new DefaultBoard(new DefaultBoardGenerator(42L));
        Edge edge = board.getEdges().stream()
                .filter(e -> board.getEndpoints(e).size() == 2)
                .findFirst()
                .orElseThrow();

        List<Vertex> endpoints = board.getEndpoints(edge);
        List<Edge> adjacentEdges = board.getAdjacentEdges(edge);

        assertFalse(adjacentEdges.contains(edge));
        assertFalse(adjacentEdges.isEmpty());
        assertTrue(adjacentEdges.stream()
                .allMatch(adjacent -> board.getEndpoints(adjacent).stream().anyMatch(endpoints::contains)));
    }

    /**
     * Achievements handle ties and holder reduction.
     */
    @Test
    void achievementsHandleTiesAndHolderReduction() {
        AdjustablePlayer p1 = new AdjustablePlayer(0, "P1");
        AdjustablePlayer p2 = new AdjustablePlayer(1, "P2");
        GameEngine game = newGame(List.of(p1, p2));

        p1.roadLength = 6;
        p2.roadLength = 5;
        game.updateAchievements();
        assertEquals(p1, game.getLongestRoadHolder().orElseThrow());

        p2.roadLength = 6;
        game.updateAchievements();
        assertEquals(p1, game.getLongestRoadHolder().orElseThrow());

        p1.roadLength = 5;
        p2.roadLength = 5;
        game.updateAchievements();
        assertTrue(game.getLongestRoadHolder().isEmpty());

        p1.armyCount = 3;
        game.updateAchievements();
        assertEquals(p1, game.getLargestArmyHolder().orElseThrow());

        p2.armyCount = 3;
        game.updateAchievements();
        assertEquals(p1, game.getLargestArmyHolder().orElseThrow());

        p2.armyCount = 4;
        game.updateAchievements();
        assertEquals(p2, game.getLargestArmyHolder().orElseThrow());
    }

    /**
     * Bot turn plan executes through game engine.
     */
    @Test
    void botTurnPlanExecutesThroughGameEngine() {
        GameEngine game = newGame(1);
        PlayerStrategy strategy = view -> BotTurnPlan.of(new RollDiceCommand(), new EndTurnCommand());

        Response<Void> response = game.executeBotTurn(strategy);

        assertTrue(response.isSuccess());
        assertEquals(1, game.getTurnCounter());
    }

    /**
     * New game.
     *
     * @param playerCount the player count
     * @return the new game value
     */
    private GameEngine newGame(int playerCount) {
        return newGameWithFactory(board -> {
            List<Player> players = new ArrayList<>();
            for (int i = 0; i < playerCount; i++) {
                players.add(new DefaultPlayer(i, "P" + i, "#000000", board));
            }
            return players;
        });
    }

    /**
     * New game.
     *
     * @param players the players
     * @return the new game value
     */
    private GameEngine newGame(List<Player> players) {
        return newGameWithFactory(board -> players);
    }

    /**
     * New game with factory.
     *
     * @param playerFactory the player factory
     * @return the new game with factory value
     */
    private GameEngine newGameWithFactory(java.util.function.Function<Board, List<Player>> playerFactory) {
        return GameEngineFactory.create(new GameSetup() {
            @Override
            public List<Player> setupPlayers(Board board) {
                return playerFactory.apply(board);
            }

            @Override
            public BoardGenerator setupBoardGenerator() {
                return new DefaultBoardGenerator(42L);
            }

            @Override
            public List<DevelopmentCard> setupDevelopmentCards() {
                return new ArrayList<>();
            }
        });
    }

    /**
     * Find two resource tiles with same roll.
     *
     * @param board the board
     * @return the find two resource tiles with same roll value
     */
    private List<Tile> findTwoResourceTilesWithSameRoll(DefaultBoard board) {
        Map<Integer, List<Tile>> byNumber = new HashMap<>();
        for (Tile tile : board.getTiles()) {
            if (tile.type().toResource() != null) {
                byNumber.computeIfAbsent(tile.number(), ignored -> new ArrayList<>()).add(tile);
            }
        }
        return byNumber.values().stream()
                .filter(tiles -> tiles.size() >= 2)
                .filter(tiles -> tiles.stream().map(t -> t.type().toResource()).distinct().count() >= 2)
                .findFirst()
                .orElseThrow();
    }

    /**
     * Place structure.
     *
     * @param vertex the vertex
     * @param player the player
     * @param type the type
     */
    private void placeStructure(Vertex vertex, Player player, Structure.Type type) {
        Structure structure = new Structure(type, player, null);
        vertex.setStructure(structure);
        player.addStructure(structure);
    }

    /**
     * Sets the bank supply.
     *
     * @param game the game
     * @param overrides the overrides
     */
    private void setBankSupply(GameEngine game, Map<ResourceType, Integer> overrides) {
        Map<ResourceType, Integer> supply = new EnumMap<>(ResourceType.class);
        for (ResourceType type : ResourceType.values()) {
            supply.put(type, overrides.getOrDefault(type, 0));
        }
        ((DefaultBank) game.getBank()).replaceSupply(supply);
    }

    /**
     * AdjustablePlayer represents the Adjustable player class.
     */
    private static class AdjustablePlayer extends DefaultPlayer {
        /**
         * The road length.
         */
        int roadLength = 0;
        /**
         * The army count.
         */
        int armyCount = 0;

        /**
         * Constructs a new AdjustablePlayer.
         *
         * @param id the id
         * @param name the name
         */
        AdjustablePlayer(int id, String name) {
            super(id, name, "#000000", new DefaultBoard(new DefaultBoardGenerator(42L)));
        }

        /**
         * Gets the road length.
         *
         * @return the get road length value
         */
        @Override
        public int getRoadLength() {
            return roadLength;
        }

        /**
         * Gets the army count.
         *
         * @return the get army count value
         */
        @Override
        public int getArmyCount() {
            return armyCount;
        }
    }
}
