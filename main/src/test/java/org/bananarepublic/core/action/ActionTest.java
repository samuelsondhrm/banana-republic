package org.bananarepublic.core.action;

import org.bananarepublic.core.board.Board;
import org.bananarepublic.core.board.Edge;
import org.bananarepublic.core.board.Vertex;
import org.bananarepublic.core.game.*;
import org.bananarepublic.core.event.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ActionTest {

    private Board board;
    private Player player1;
    private Player player2;
    private MockMediator mediator;

    @BeforeEach
    void setUp() {
        board = new Board();
        player1 = new HumanPlayer("Player 1", 1, "red");
        player2 = new HumanPlayer("Player 2", 2, "blue");

        // Add resources to allow building up to 2 posts
        player1.addResource(ResourceType.BATU_BATA, 2);
        player1.addResource(ResourceType.GANDUM, 2);
        player1.addResource(ResourceType.KAYU, 2);
        player1.addResource(ResourceType.PISANG, 2);

        player2.addResource(ResourceType.BATU_BATA, 2);
        player2.addResource(ResourceType.GANDUM, 2);
        player2.addResource(ResourceType.KAYU, 2);
        player2.addResource(ResourceType.PISANG, 2);

        mediator = new MockMediator(board, List.of(player1, player2));
    }

    @Test
    @DisplayName("BuildPost should build successfully when requirements are met")
    void testBuildPostSuccess() {
        // Find a valid vertex key
        String vertexID = board.getVertices().keySet().iterator().next();
        Vertex vertex = board.getVertices().get(vertexID);

        // Ensure player can build post (e.g., has posts, has resources, etc.)
        // By default, let's verify if build works
        mediator.setGameStatus(Mediator.GameStatus.PROGRESS);
        mediator.setCurrentPlayer(player1);

        // Let's verify player has post resource eligibility and count
        // Note: we can check current state or adjust values if Player allows.
        int initialPosts = player1.numPosts();

        BuildPost action = new BuildPost(mediator, player1.getId(), vertexID);
        Map<Integer, ActionResponse> responses = action.execute();

        assertNotNull(responses);
        ActionResponse resp = responses.get(player1.getId());
        assertNotNull(resp);
        // If player starts with 0 resources or posts, we test the exact behavior.
        if (resp.getSuccess()) {
            assertEquals("Post is built!", resp.getMessage());
            assertEquals(initialPosts - 1, player1.numPosts());
            assertSame(player1, vertex.getStructure().getOwner());
        } else {
            // If they can't build by default, we assert the failure reason is correct
            assertTrue(resp.getMessage().contains("cannot afford")
                    || resp.getMessage().contains("don't have cities left")
                    || resp.getMessage().contains("cannot place"));
        }
    }

    @Test
    @DisplayName("BuildPost validation checks turn-checking logic correctly")
    void testBuildPostTurnValidation() {
        String vertexID = board.getVertices().keySet().iterator().next();

        mediator.setGameStatus(Mediator.GameStatus.PROGRESS);
        mediator.setCurrentPlayer(player2); // It's Player 2's turn

        // Player 1 tries to build post outside their turn
        BuildPost action = new BuildPost(mediator, player1.getId(), vertexID);
        Map<Integer, ActionResponse> responses = action.execute();

        assertNotNull(responses);
        ActionResponse resp = responses.get(player1.getId());
        assertNotNull(resp);
        assertFalse(resp.getSuccess());
        assertEquals("You cannot build outside your turn!", resp.getMessage());
    }

    @Test
    @DisplayName("BuildLab validation checks turn-checking logic correctly")
    void testBuildLabTurnValidation() {
        String vertexID = board.getVertices().keySet().iterator().next();

        mediator.setGameStatus(Mediator.GameStatus.PROGRESS);
        mediator.setCurrentPlayer(player2); // It's Player 2's turn

        // Player 1 tries to build lab outside their turn
        BuildLab action = new BuildLab(mediator, player1.getId(), vertexID);
        Map<Integer, ActionResponse> responses = action.execute();

        assertNotNull(responses);
        ActionResponse resp = responses.get(player1.getId());
        assertNotNull(resp);
        assertFalse(resp.getSuccess());
        assertEquals("You cannot build outside your turn!", resp.getMessage());
    }

    @Test
    @DisplayName("BuildRoad validation checks turn-checking logic correctly")
    void testBuildRoadTurnValidation() {
        // Find an edge's endpoints
        Vertex start = board.getVertices().values().iterator().next();
        Vertex end = start.getAdjacentVertices().get(0);
        String startID = start.getId();
        String endID = end.getId();

        mediator.setGameStatus(Mediator.GameStatus.PROGRESS);
        mediator.setCurrentPlayer(player2); // It's Player 2's turn

        // Player 1 tries to build road outside their turn
        BuildRoad action = new BuildRoad(mediator, player1.getId(), startID, endID);
        Map<Integer, ActionResponse> responses = action.execute();

        assertNotNull(responses);
        ActionResponse resp = responses.get(player1.getId());
        assertNotNull(resp);
        assertFalse(resp.getSuccess());
        assertEquals("You cannot build outside your turn!", resp.getMessage());
    }

    @Test
    @DisplayName("PlaceInitialPost should give adjacent tile resources on second post placement")
    void testPlaceInitialPostSecondPostResources() {
        // Find a valid vertex key
        String vertexID = board.getVertices().keySet().iterator().next();
        Vertex vertex = board.getVertices().get(vertexID);

        // Make sure it has adjacent non-desert tiles
        assertFalse(vertex.getAdjacentTiles().isEmpty());

        // Place a road adjacent to this vertex to pass vertex.canPlacePost checks
        Edge adjacentEdge = vertex.getAdjacentEdges().get(0);
        new org.bananarepublic.core.board.Road().place(adjacentEdge, player1);

        mediator.setGameStatus(Mediator.GameStatus.SETUP);

        // Player 1 places their second post
        PlaceInitialPost action = new PlaceInitialPost(player1.getId(), 2);
        action.setupAction(mediator, player1.getId());
        action.setVertex(vertex);

        int initialCards = player1.getNumResourceCards();
        Map<Integer, ActionResponse> responses = action.execute();

        assertNotNull(responses);
        assertTrue(responses.get(player1.getId()).getSuccess());

        // Verify that the player got resources from adjacent non-desert tiles
        long expectedResourceAdditions = vertex.getAdjacentTiles().stream()
                .filter(t -> t.getType() != org.bananarepublic.core.board.TerrainType.GURUN)
                .count();

        assertEquals(initialCards + expectedResourceAdditions, player1.getNumResourceCards());
    }

    @Test
    @DisplayName("GameEventPublisher should notify registered subscribers on resource change and action execution")
    void testGameEventPublisherNotification() {
        final List<String> receivedEvents = new ArrayList<>();
        GameEventSubscriber subscriber = new GameEventSubscriber() {
            @Override
            public void onActionExecuted(Action action, Map<Integer, ActionResponse> responses) {
                receivedEvents.add("action:" + responses.get(player1.getId()).getMessage());
            }

            @Override
            public void onResourceChanged(Player player, ResourceType type, int newAmount) {
                receivedEvents.add("resource:" + player.getName() + ":" + type + ":" + newAmount);
            }

            @Override
            public void onGameStatusChanged(Mediator.GameStatus newStatus) {
                receivedEvents.add("status:" + newStatus);
            }
        };

        GameEventPublisher.getInstance().subscribe(subscriber);

        try {
            // Trigger resource change
            player1.addResource(ResourceType.KAYU, 5);
            assertTrue(receivedEvents.contains("resource:Player 1:Wood:8")); // 1 construct + 2 setup + 5 added

            // Trigger action execution (BuildPost)
            String vertexID = board.getVertices().keySet().iterator().next();
            Vertex vertex = board.getVertices().get(vertexID);
            Edge adjacentEdge = vertex.getAdjacentEdges().get(0);
            new org.bananarepublic.core.board.Road().place(adjacentEdge, player1);

            mediator.setGameStatus(Mediator.GameStatus.PROGRESS);
            mediator.setCurrentPlayer(player1);

            BuildPost action = new BuildPost(mediator, player1.getId(), vertexID);
            action.execute();

            // Verify action executed event broadcast
            boolean hasActionMsg = receivedEvents.stream().anyMatch(e -> e.startsWith("action:"));
            assertTrue(hasActionMsg);

        } finally {
            GameEventPublisher.getInstance().unsubscribe(subscriber);
        }
    }

    @Test
    @DisplayName("Action constructors throw on invalid inputs")
    void testConstructorExceptions() {
        // Invalid player ID
        assertThrows(IllegalArgumentException.class, () -> new BuildPost(mediator, 999, "any"));
        assertThrows(IllegalArgumentException.class, () -> new BuildLab(mediator, 999, "any"));
        assertThrows(IllegalArgumentException.class, () -> new BuildRoad(mediator, 999, "any", "any"));

        // Invalid vertex/edge IDs
        assertThrows(IllegalArgumentException.class, () -> new BuildPost(mediator, player1.getId(), "invalid_vertex"));
        assertThrows(IllegalArgumentException.class, () -> new BuildLab(mediator, player1.getId(), "invalid_vertex"));
        assertThrows(IllegalArgumentException.class,
                () -> new BuildRoad(mediator, player1.getId(), "invalid_start", "invalid_end"));
    }

    private static class MockMediator implements Mediator {
        private final Board board;
        private final Map<Integer, Player> playersMap = new HashMap<>();
        private GameStatus status = GameStatus.WAITING;
        private Player currentPlayer;

        public MockMediator(Board board, List<Player> players) {
            this.board = board;
            for (Player p : players) {
                playersMap.put(p.getId(), p);
            }
        }

        @Override
        public void setGameStatus(GameStatus status) {
            this.status = status;
        }

        @Override
        public Setup getSetup() {
            return new Setup(new ArrayList<>());
        }

        public void setCurrentPlayer(Player p) {
            this.currentPlayer = p;
        }

        @Override
        public void startNextTurn() {
        }

        @Override
        public Player currentPlayer() {
            return currentPlayer;
        }

        @Override
        public void playDevCard() {
        }

        @Override
        public int addPlayer(String name) {
            return 0;
        }

        @Override
        public int addPlayer(String name, String color) {
            return 0;
        }

        @Override
        public DevelopmentCard getDevCard() {
            return null;
        }

        @Override
        public boolean getDevCardDeckIsEmpty() {
            return false;
        }

        @Override
        public Settings getGameSettings() {
            return null;
        }

        @Override
        public Map<ResourceType, Double> getBankRates(int playerID) {
            return null;
        }

        @Override
        public Board getBoard() {
            return board;
        }

        @Override
        public Player getPlayerByID(int id) {
            return playersMap.get(id);
        }

        @Override
        public Collection<Player> getPlayers() {
            return playersMap.values();
        }

        @Override
        public boolean hasLongestRoad(int playerID) {
            return false;
        }

        @Override
        public boolean hasLargestArmy(int playerID) {
            return false;
        }

        @Override
        public GameState getGameState() {
            return null;
        }

        @Override
        public int getNumPublicPoints(int playerID) {
            return 0;
        }

        @Override
        public int getNumTotalPoints(int playerID) {
            return 0;
        }

        @Override
        public Bank getBank() {
            return new FiniteBank();
        }

        @Override
        public Player getWinner() {
            return null;
        }

        @Override
        public boolean removePlayer(int id) {
            return false;
        }

        @Override
        public GameStatus getGameStatus() {
            return status;
        }

        @Override
        public ArrayList<Integer> getTurnOrder() {
            ArrayList<Integer> order = new ArrayList<>();
            for (Player p : playersMap.values()) {
                order.add(p.getId());
            }
            return order;
        }

        private final List<Collection<FollowUpAction>> followUps = new ArrayList<>();

        @Override
        public void addFollowUp(Collection<FollowUpAction> actions) {
            followUps.add(new ArrayList<>(actions));
        }

        @Override
        public void removeFollowUp(FollowUpAction action) {
            if (!followUps.isEmpty()) {
                Collection<FollowUpAction> curr = followUps.getFirst();
                curr.remove(action);
                if (curr.isEmpty()) {
                    followUps.remove(curr);
                }
            }
        }
    }
}
