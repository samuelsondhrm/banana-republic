package org.bananarepublic.core.engine;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.*;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.player.DefaultPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TradeTest represents the Trade test class.
 */
public class TradeTest {

    /**
     * The board.
     */
    private DefaultBoard board;
    /**
     * The player1.
     */
    private DefaultPlayer player1;
    /**
     * The player2.
     */
    private DefaultPlayer player2;
    /**
     * The game.
     */
    private GameEngine game;

    /**
     * Sets the up.
     */
    @BeforeEach
    void setUp() {
        board = new DefaultBoard(new DefaultBoardGenerator(42L));
        player1 = new DefaultPlayer(0, "Alice", "#C0392B", board);
        player2 = new DefaultPlayer(1, "Bob", "#2980B9", board);

        GameSetup setup = new GameSetup() {
            @Override
            public List<Player> setupPlayers(Board b) {
                return List.of(player1, player2);
            }

            @Override
            public BoardGenerator setupBoardGenerator() {
                return new DefaultBoardGenerator(42L);
            }

            @Override
            public List<DevelopmentCard> setupDevelopmentCards() {
                return new ArrayList<>();
            }
        };
        game = GameEngineFactory.create(setup);
    }

    @Test
    @DisplayName("Domestic trade executes successfully between two players")
    void testDomesticTradeSuccess() {
        // Player 1: starts with 2 Wood, 0 Brick
        // Player 2: starts with 0 Wood, 2 Brick
        player1.addResource(ResourceType.WOOD, 2);
        player2.addResource(ResourceType.BRICK, 2);

        Map<ResourceType, Integer> offer = new HashMap<>();
        offer.put(ResourceType.WOOD, 1);

        Map<ResourceType, Integer> request = new HashMap<>();
        request.put(ResourceType.BRICK, 1);

        TradeOffer tradeOffer = new TradeOffer(offer, request);

        // Player 1 proposes
        Response<Void> offerRes = game.offerTrade(player1, tradeOffer);
        assertTrue(offerRes.isSuccess());

        // Player 2 accepts
        Response<Void> acceptRes = game.acceptTrade(player2, tradeOffer);
        assertTrue(acceptRes.isSuccess());

        // Verify resource transfers
        assertEquals(1, player1.getResourceCount(ResourceType.WOOD));
        assertEquals(1, player1.getResourceCount(ResourceType.BRICK));
        assertEquals(1, player2.getResourceCount(ResourceType.WOOD));
        assertEquals(1, player2.getResourceCount(ResourceType.BRICK));
    }

    @Test
    @DisplayName("Domestic trade validation fails if player does not have enough resources")
    void testDomesticTradeInsufficientResources() {
        // Player 1 has 0 Wood
        player2.addResource(ResourceType.BRICK, 2);

        Map<ResourceType, Integer> offer = new HashMap<>();
        offer.put(ResourceType.WOOD, 1);

        Map<ResourceType, Integer> request = new HashMap<>();
        request.put(ResourceType.BRICK, 1);

        TradeOffer tradeOffer = new TradeOffer(offer, request);

        // Player 1 proposes (should fail in offerTrade validation)
        Response<Void> offerRes = game.offerTrade(player1, tradeOffer);
        assertFalse(offerRes.isSuccess());

        // Add Wood to Player 1 so offer succeeds, but Player 2 has no Brick
        player1.addResource(ResourceType.WOOD, 1);
        player2.removeResource(ResourceType.BRICK, 2); // Player 2 has 0 Brick now

        Response<Void> offerRes2 = game.offerTrade(player1, tradeOffer);
        assertTrue(offerRes2.isSuccess());

        Response<Void> acceptRes = game.acceptTrade(player2, tradeOffer);
        assertFalse(acceptRes.isSuccess());
    }

    @Test
    @DisplayName("Bank trade works with default 4:1 ratio")
    void testDefaultBankTrade() {
        // Player 1 has 4 Wood, wants 1 Ore
        player1.addResource(ResourceType.WOOD, 4);
        // Bank starts with 19 Ore

        Map<ResourceType, Integer> offer = new HashMap<>();
        offer.put(ResourceType.WOOD, 4);

        Map<ResourceType, Integer> request = new HashMap<>();
        request.put(ResourceType.ORE, 1);

        TradeOffer tradeOffer = new TradeOffer(offer, request);

        Response<Void> tradeRes = game.acceptTrade(game.getBank(), tradeOffer);
        assertTrue(tradeRes.isSuccess());

        assertEquals(0, player1.getResourceCount(ResourceType.WOOD));
        assertEquals(1, player1.getResourceCount(ResourceType.ORE));
        assertEquals(23, game.getBank().getResourceCount(ResourceType.WOOD)); // 19 + 4
        assertEquals(18, game.getBank().getResourceCount(ResourceType.ORE)); // 19 - 1
    }

    @Test
    @DisplayName("Bank trade fails with wrong ratio or insufficient resources")
    void testBankTradeFailures() {
        // 1. Wrong ratio: offering 3 Wood instead of 4
        player1.addResource(ResourceType.WOOD, 3);
        Map<ResourceType, Integer> offer = new HashMap<>();
        offer.put(ResourceType.WOOD, 3);
        Map<ResourceType, Integer> request = new HashMap<>();
        request.put(ResourceType.ORE, 1);

        TradeOffer wrongRatioTrade = new TradeOffer(offer, request);
        Response<Void> res1 = game.acceptTrade(game.getBank(), wrongRatioTrade);
        assertFalse(res1.isSuccess());

        // 2. Insufficient resources: offering 4, but player only has 3
        offer.put(ResourceType.WOOD, 4);
        TradeOffer insufficientTrade = new TradeOffer(offer, request);
        Response<Void> res2 = game.acceptTrade(game.getBank(), insufficientTrade);
        assertFalse(res2.isSuccess());
    }

    @Test
    @DisplayName("Bank trade works with 3:1 general harbor")
    void testGeneralHarborBankTrade() {
        // Find general harbor
        Harbor generalHarbor = board.getHarbors().stream()
                .filter(h -> h.getType() == Harbor.Type.GENERAL)
                .findFirst().orElse(null);
        assertNotNull(generalHarbor);

        // Build watch tower at one of the general harbor's vertices
        Vertex vertex = board.getVertex(generalHarbor.getV0()).orElse(null);
        assertNotNull(vertex);

        Structure watchTower = new Structure(Structure.Type.WATCH_TOWER, player1, generalHarbor);
        vertex.setStructure(watchTower);
        player1.addStructure(watchTower);

        // Verify player1 getTradeRatio is 3
        assertEquals(3, game.getBank().getTradeRatio(player1, ResourceType.WOOD));
        assertEquals(3, game.getBank().getTradeRatio(player1, ResourceType.BRICK));

        // Player 1 has 3 Wood, wants 1 Ore
        player1.addResource(ResourceType.WOOD, 3);

        Map<ResourceType, Integer> offer = new HashMap<>();
        offer.put(ResourceType.WOOD, 3);
        Map<ResourceType, Integer> request = new HashMap<>();
        request.put(ResourceType.ORE, 1);

        TradeOffer tradeOffer = new TradeOffer(offer, request);
        Response<Void> res = game.acceptTrade(game.getBank(), tradeOffer);
        assertTrue(res.isSuccess());

        assertEquals(0, player1.getResourceCount(ResourceType.WOOD));
        assertEquals(1, player1.getResourceCount(ResourceType.ORE));
    }

    @Test
    @DisplayName("Bank trade works with 2:1 specialized harbor")
    void testSpecializedHarborBankTrade() {
        // Find WOOD specialized harbor
        Harbor woodHarbor = board.getHarbors().stream()
                .filter(h -> h.getType() == Harbor.Type.WOOD)
                .findFirst().orElse(null);
        assertNotNull(woodHarbor);

        Vertex vertex = board.getVertex(woodHarbor.getV0()).orElse(null);
        assertNotNull(vertex);

        Structure watchTower = new Structure(Structure.Type.WATCH_TOWER, player1, woodHarbor);
        vertex.setStructure(watchTower);
        player1.addStructure(watchTower);

        // Verify player1 getTradeRatio for WOOD is 2, but other resources remain 4
        assertEquals(2, game.getBank().getTradeRatio(player1, ResourceType.WOOD));
        assertEquals(4, game.getBank().getTradeRatio(player1, ResourceType.BRICK));

        // Player 1 has 2 Wood, wants 1 Ore
        player1.addResource(ResourceType.WOOD, 2);

        Map<ResourceType, Integer> offer = new HashMap<>();
        offer.put(ResourceType.WOOD, 2);
        Map<ResourceType, Integer> request = new HashMap<>();
        request.put(ResourceType.ORE, 1);

        TradeOffer tradeOffer = new TradeOffer(offer, request);
        Response<Void> res = game.acceptTrade(game.getBank(), tradeOffer);
        assertTrue(res.isSuccess());

        assertEquals(0, player1.getResourceCount(ResourceType.WOOD));
        assertEquals(1, player1.getResourceCount(ResourceType.ORE));
    }
}
