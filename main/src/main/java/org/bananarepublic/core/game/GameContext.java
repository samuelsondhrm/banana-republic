package org.bananarepublic.core.game;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.model.Bank;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.DiceResult;
import org.bananarepublic.api.model.GameSetup;
import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.Harbor;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.model.Structure;
import org.bananarepublic.api.model.TradeOffer;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.model.ConcreteBank;
import org.bananarepublic.core.model.SpecialCard;
import org.bananarepublic.core.model.VictoryPointCard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Central game engine implementing GameState.
 */
public class GameContext implements GameState {
    private final ConcreteBoard board;
    private final List<Player> players;
    private final Bank bank;
    private final List<DevelopmentCard> cardDeck;
    private final Random random = new Random();

    private SpecialCard longestRoadCard = new SpecialCard(SpecialCard.Type.LONGEST_ROAD);
    private SpecialCard largestArmyCard = new SpecialCard(SpecialCard.Type.LARGEST_ARMY);
    private Player longestRoadHolder = null;
    private Player largestArmyHolder = null;

    private int currentPlayerIndex = 0;
    private int turnCounter = 0;
    private boolean gameOver = false;
    private DiceResult lastDiceResult = new DiceResult(0, 0);

    // TODO: Unused attibutes
    private TradeOffer activeOffer = null;
    private Player activeProposer = null;

    private Setup setup = null;
    private final List<DevelopmentCard> boughtThisTurn = new ArrayList<>();
    private boolean playedDevCardThisTurn = false;

    public GameContext(GameSetup initializer) {
        this.board = new ConcreteBoard(initializer.setupBoardGenerator());
        this.players = initializer.setupPlayers(this.board);
        this.bank = new ConcreteBank();
        this.cardDeck = new ArrayList<>(initializer.setupDevelopmentCards());

        if (this.players != null && !this.players.isEmpty()) {
            List<Integer> order = new ArrayList<>();
            for (int i = 0; i < this.players.size(); i++) {
                order.add(this.players.get(i).getId());
            }
            for (int i = this.players.size() - 1; i >= 0; i--) {
                order.add(this.players.get(i).getId());
            }
            this.setup = new Setup(order);
            // Sync currentPlayerIndex to setup current player
            int firstId = this.setup.getCurrentPlayerID();
            for (int i = 0; i < this.players.size(); i++) {
                if (this.players.get(i).getId() == firstId) {
                    this.currentPlayerIndex = i;
                    break;
                }
            }
        }
    }

    /**
     * Restores a game from persisted snapshot components (see
     * {@code GameSnapshotRestore}).
     */
    public static GameContext createForRestore(
            ConcreteBoard board,
            List<Player> players,
            ConcreteBank bank,
            List<DevelopmentCard> deck) {
        return new GameContext(board, players, bank, deck);
    }

    private GameContext(
            ConcreteBoard board,
            List<Player> players,
            ConcreteBank bank,
            List<DevelopmentCard> deck) {
        this.board = board;
        this.players = new ArrayList<>(players);
        this.bank = bank;
        this.cardDeck = new ArrayList<>(deck);
    }

    /**
     * Applies saved turn metadata after a restore.
     */
    public void restoreTurnState(int currentPlayerIndex, DiceResult dice, boolean markGameOver) {
        if (currentPlayerIndex >= 0 && currentPlayerIndex < players.size()) {
            this.currentPlayerIndex = currentPlayerIndex;
            for (int i = 0; i < players.size(); i++) {
                players.get(i).setActive(i == currentPlayerIndex);
            }
        }
        this.lastDiceResult = dice;
        this.gameOver = markGameOver;
    }

    /**
     * Restores special award card holders from save data.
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

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return cardDeck;
    }

    // CardEffectContext

    @Override
    public List<Player> getAllPlayers() {
        return players;
    }

    @Override
    public Bank getBank() {
        return bank;
    }

    @Override
    public Board getBoard() {
        return board;
    }

    // Query

    @Override
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    @Override
    public Optional<Player> getPlayerById(int id) {
        return players.stream().filter(p -> p.getId() == id).findFirst();
    }

    @Override
    public DiceResult getDiceResult() {
        return lastDiceResult;
    }

    @Override
    public boolean isSetupPhase() {
        if (setup == null)
            return false;
        try {
            setup.getCurrentPlayerID();
            return true;
        } catch (UnsupportedOperationException e) {
            return false;
        }
    }

    public Setup getSetup() {
        return setup;
    }

    @Override
    public Optional<Player> getWinner() {
        for (Player player : players) {
            if (player.getSecretPoints() >= 10) {
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Player> getLongestRoadHolder() {
        return Optional.ofNullable(longestRoadHolder);
    }

    @Override
    public Optional<Player> getLargestArmyHolder() {
        return Optional.ofNullable(largestArmyHolder);
    }

    // ── Valid-placement queries ────────────────────────────────────────────

    @Override
    public Collection<Vertex> getValidPostPlacements(Player player) {
        if (isSetupPhase()) {
            return getValidInitialPlacements();
        }
        return board.getVertices().stream()
                .filter(Vertex::isEmpty)
                .filter(v -> board.getAdjacentVertices(v).stream().allMatch(Vertex::isEmpty))
                .filter(v -> board.getAdjacentEdges(v).stream()
                        .anyMatch(e -> player.equals(e.getRoadOwner())))
                .toList();
    }

    @Override
    public Collection<Edge> getValidRoadPlacements(Player player) {
        if (isSetupPhase()) {
            Vertex lastPost = setup.getLastBuiltPost();
            if (lastPost == null) {
                return List.of();
            }
            return board.getAdjacentEdges(lastPost).stream()
                    .filter(e -> !e.hasRoad())
                    .toList();
        }
        return board.getEdges().stream()
                .filter(e -> !e.hasRoad())
                .filter(e -> {
                    boolean adjToStructure = board.getEndpoints(e).stream()
                            .anyMatch(v -> v.getStructure() != null
                                    && player.equals(v.getStructure().getOwner()));
                    boolean adjToRoad = board.getEndpoints(e).stream()
                            .anyMatch(v -> board.getAdjacentEdges(v).stream()
                                    .anyMatch(adj -> !adj.equals(e)
                                            && player.equals(adj.getRoadOwner())));
                    return adjToStructure || adjToRoad;
                })
                .toList();
    }

    @Override
    public Collection<Vertex> getValidLabPlacements(Player player) {
        return board.getVertices().stream()
                .filter(v -> v.getStructure() != null
                        && v.getStructure().getType() == Structure.Type.WATCH_TOWER
                        && player.equals(v.getStructure().getOwner()))
                .toList();
    }

    @Override
    public Collection<Vertex> getValidInitialPlacements() {
        return board.getVertices().stream()
                .filter(Vertex::isEmpty)
                .filter(v -> board.getAdjacentVertices(v).stream().allMatch(Vertex::isEmpty))
                .toList();
    }

    // ── Actions ────────────────────────────────────────────────────────────

    @Override
    public Response<DiceResult> rollDice() {
        int d1 = random.nextInt(6) + 1;
        int d2 = random.nextInt(6) + 1;
        lastDiceResult = new DiceResult(d1, d2);
        return Response.ok(lastDiceResult,
                "Rolled dice: " + d1 + " and " + d2 + " (Total: " + lastDiceResult.total() + ")");
    }

    @Override
    public Response<DiceResult> rollDice(int d1, int d2) {
        lastDiceResult = new DiceResult(d1, d2);
        return Response.ok(lastDiceResult,
                "Rolled dice: " + d1 + " and " + d2 + " (Total: " + lastDiceResult.total() + ")");
    }

    @Override
    public Response<Void> gatherResource(int diceNumber, Board board) {
        List<Tile> tiles = board.getTiles().stream()
                .filter(tile -> tile.number() == diceNumber && !tile.hasPurpleNimon())
                .toList();

        Map<ResourceType, Integer> resourcesToGive = new HashMap<>();
        for (Tile tile : tiles) {
            ResourceType resourceType = tile.type().toResource();
            if (resourceType == null)
                continue;

            for (Vertex vertex : board.getVertices(tile)) {
                if (vertex.getStructure() != null) {
                    int amount = vertex.getStructure().getPoint();
                    resourcesToGive.merge(resourceType, amount, Integer::sum);
                }
            }
        }

        // Handle bank shortage
        for (Map.Entry<ResourceType, Integer> entry : resourcesToGive.entrySet()) {
            if (!bank.hasResource(entry.getKey(), entry.getValue())) {
                List<Player> affectedPlayers = tiles.stream()
                        .flatMap(tile -> board.getVertices(tile).stream())
                        .filter(vertex -> vertex.getStructure() != null)
                        .map(vertex -> vertex.getStructure().getOwner())
                        .distinct()
                        .collect(Collectors.toList());

                if (affectedPlayers.size() > 1) {
                    return Response.err("Bank does not have enough resources to distribute");
                }

                // Give as much as bank has
                for (Map.Entry<ResourceType, Integer> resourceEntry : resourcesToGive.entrySet()) {
                    int available = bank.getResourceCount(resourceEntry.getKey());
                    resourceEntry.setValue(Math.max(available, 0));
                }
                break;
            }
        }

        // Take resources from bank and give to players (single pass)
        for (Tile tile : tiles) {
            ResourceType resourceType = tile.type().toResource();
            if (resourceType == null)
                continue;

            for (Vertex vertex : board.getVertices(tile)) {
                if (vertex.getStructure() != null) {
                    int amount = vertex.getStructure().getPoint();
                    int available = resourcesToGive.getOrDefault(resourceType, 0);
                    int toGive = Math.min(amount, available);
                    if (toGive > 0 && bank.hasResource(resourceType, toGive)) {
                        bank.takeResource(resourceType, toGive);
                        vertex.getStructure().getOwner().addResource(resourceType, toGive);
                        resourcesToGive.put(resourceType, available - toGive);
                    }
                }
            }
        }

        return Response.ok("Resources gathered successfully");
    }

    // ── TradeState ────────────────────────────────────────────────────────
    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        if (!proposer.equals(getCurrentPlayer())) {
            return Response.err("Only the active player can propose a trade");
        }
        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            if (proposer.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response.err("Proposer does not have enough " + entry.getKey() + " to offer");
            }
        }
        this.activeOffer = trade;
        this.activeProposer = proposer;
        return Response.ok("Trade offer proposed successfully");
    }

    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        return acceptTrade(bank, trade);
    }

    @Override
    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        for (Map.Entry<ResourceType, Integer> entry : counter.getOffer().entrySet()) {
            if (proposer.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response.err("Counter-proposer does not have enough " + entry.getKey() + " to offer");
            }
        }
        this.activeOffer = counter;
        this.activeProposer = proposer;
        return Response.ok("Counter offer proposed successfully");
    }

    @Override
    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        Player proposer = acceptor.equals(getCurrentPlayer()) ? activeProposer : getCurrentPlayer();
        if (proposer == null) {
            return Response.err("No active trade proposer found");
        }

        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            if (proposer.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response
                        .err(proposer.getName() + " does not have enough " + entry.getKey() + " to complete the trade");
            }
        }
        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            if (acceptor.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response
                        .err(acceptor.getName() + " does not have enough " + entry.getKey() + " to complete the trade");
            }
        }

        // Execute transfer
        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            proposer.removeResource(entry.getKey(), entry.getValue());
            acceptor.addResource(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            acceptor.removeResource(entry.getKey(), entry.getValue());
            proposer.addResource(entry.getKey(), entry.getValue());
        }

        this.activeOffer = null;
        this.activeProposer = null;

        return Response.ok("Trade accepted and executed successfully");
    }

    @Override
    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        Player proposer = getCurrentPlayer();
        if (proposer == null) {
            return Response.err("No active player to trade with the bank");
        }

        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            if (proposer.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response.err("You do not have enough " + entry.getKey() + " to trade");
            }
        }

        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            if (!acceptor.hasResource(entry.getKey(), entry.getValue())) {
                return Response.err("The bank does not have enough " + entry.getKey() + " in supply");
            }
        }

        int totalGainedExpected = 0;
        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            ResourceType offeredResource = entry.getKey();
            int offeredQty = entry.getValue();
            if (offeredQty > 0) {
                int ratio = acceptor.getTradeRatio(proposer, offeredResource);
                if (offeredQty % ratio != 0) {
                    return Response.err("Offered quantity of " + offeredResource + " (" + offeredQty
                            + ") must be a multiple of the trade ratio " + ratio + ":1");
                }
                totalGainedExpected += offeredQty / ratio;
            }
        }

        int totalWanted = 0;
        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            totalWanted += entry.getValue();
        }

        if (totalWanted == 0) {
            return Response.err("You must request at least one resource");
        }

        if (totalGainedExpected != totalWanted) {
            return Response
                    .err("Offered resources do not match the required trade ratio for requested resources (expected "
                            + totalGainedExpected + " units, requested " + totalWanted + ")");
        }

        for (ResourceType type : trade.getOffer().keySet()) {
            if (trade.getRequest().containsKey(type)) {
                return Response.err("You cannot trade a resource for itself");
            }
        }

        // Execute bank trade
        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            proposer.removeResource(entry.getKey(), entry.getValue());
            acceptor.returnResource(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            acceptor.takeResource(entry.getKey(), entry.getValue());
            proposer.addResource(entry.getKey(), entry.getValue());
        }

        return Response.ok("Bank trade executed successfully");
    }

    @Override
    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        this.activeOffer = null;
        this.activeProposer = null;
        return Response.ok("Trade rejected successfully");
    }

    // ── Build actions ──────────────────────────────────────────────────────

    @Override
    public Response<Void> buildRoad(Player builder, Board b, Edge e, Bank bank) {
        if (builder.numRoads() <= 0) {
            return Response.err("You have reached the maximum number of roads");
        }
        if (e.getRoadOwner() != null) {
            return Response.err("There is already a road in that location");
        }

        if (isSetupPhase()) {
            Vertex lastPost = setup.getLastBuiltPost();
            if (lastPost == null) {
                return Response.err("Must place a watch tower first in setup turn");
            }
            if (!board.getEndpoints(e).contains(lastPost)) {
                return Response.err("Road must connect to the watch tower you just placed");
            }

            e.setRoad(builder);
            builder.addRoad(e);
            setup.setLastBuiltPost(null);
            setup.nextTurn();

            if (!isSetupPhase()) {
                // Setup completed
                currentPlayerIndex = 0;
                turnCounter = 1;
            } else {
                int nextPlayerId = setup.getCurrentPlayerID();
                for (int i = 0; i < players.size(); i++) {
                    if (players.get(i).getId() == nextPlayerId) {
                        currentPlayerIndex = i;
                        break;
                    }
                }
            }
            return Response.ok("Road built successfully in setup");
        }

        if (!builder.canBuildRoad()) {
            return Response.err("Not enough resources to build a road");
        }

        boolean hasAdjacentEdge = board.getAdjacentEdges(e).stream()
                .anyMatch(edge -> edge.getRoadOwner() != null && edge.getRoadOwner().equals(builder));
        boolean hasAdjacentStructure = board.getEndpoints(e).stream()
                .anyMatch(vertex -> vertex.getStructure() != null
                        && vertex.getStructure().getOwner().equals(builder));
        if (!hasAdjacentEdge && !hasAdjacentStructure) {
            return Response.err("The road must be adjacent to your own road or structure");
        }

        builder.removeResource(ResourceType.BRICK, 1);
        builder.removeResource(ResourceType.WOOD, 1);
        bank.returnResource(ResourceType.BRICK, 1);
        bank.returnResource(ResourceType.WOOD, 1);

        e.setRoad(builder);
        builder.addRoad(e);

        return Response.ok("Road built successfully");
    }

    @Override
    public Response<Void> buildWatchTower(Player builder, Board b, Vertex v, Bank bank) {
        if (builder.numPosts() <= 0) {
            return Response.err("You have reached the maximum number of watch towers");
        }
        if (v.getStructure() != null) {
            return Response.err("There is already a structure in that location");
        }

        boolean adjacentHasStructure = board.getAdjacentVertices(v).stream()
                .anyMatch(Vertex::hasStructure);
        if (adjacentHasStructure) {
            return Response.err("Watch tower must be placed at least 2 vertices away from other structures");
        }

        Harbor harbor = board.getHarbors().stream()
                .filter(h -> h.getV0().equals(v.position()) || h.getV1().equals(v.position()))
                .findFirst()
                .orElse(null);

        if (isSetupPhase()) {
            Structure watchTower = new Structure(Structure.Type.WATCH_TOWER, builder, harbor);
            v.setStructure(watchTower);
            builder.addStructure(watchTower);
            setup.setLastBuiltPost(v);

            // If it is the player's 2nd watch tower, distribute initial resources
            // Since they start with 5 and just placed their 2nd one, postsLeft is 3.
            if (builder.numPosts() == 3) {
                for (Tile tile : board.getTiles()) {
                    if (tile.type() != Tile.Type.DESERT && board.getVertices(tile).contains(v)) {
                        ResourceType r = tile.type().toResource();
                        if (r != null && bank.hasResource(r, 1)) {
                            bank.takeResource(r, 1);
                            builder.addResource(r, 1);
                        }
                    }
                }
            }
            return Response.ok("Watch tower built successfully in setup");
        }

        if (!builder.canBuildPost()) {
            return Response.err("Not enough resources to build a watch tower");
        }

        boolean hasAdjacentRoad = board.getAdjacentEdges(v).stream()
                .anyMatch(edge -> edge.getRoadOwner() != null && edge.getRoadOwner().equals(builder));
        if (!hasAdjacentRoad) {
            return Response.err("The watch tower must be adjacent to your own road");
        }

        builder.removeResource(ResourceType.BRICK, 1);
        builder.removeResource(ResourceType.WOOD, 1);
        builder.removeResource(ResourceType.GRAIN, 1);
        builder.removeResource(ResourceType.BANANA, 1);
        bank.returnResource(ResourceType.BRICK, 1);
        bank.returnResource(ResourceType.WOOD, 1);
        bank.returnResource(ResourceType.GRAIN, 1);
        bank.returnResource(ResourceType.BANANA, 1);

        Structure watchTower = new Structure(Structure.Type.WATCH_TOWER, builder, harbor);
        v.setStructure(watchTower);
        builder.addStructure(watchTower);

        return Response.ok("Watch tower built successfully");
    }

    @Override
    public Response<Void> upgradeLab(Player builder, Board b, Vertex v) {
        if (builder.numLabs() <= 0) {
            return Response.err("You have reached the maximum number of laboratories");
        }
        if (!builder.canBuildLab()) {
            return Response.err("Not enough resources to upgrade to a laboratory");
        }
        if (v.getStructure() == null || v.getStructure().getType() != Structure.Type.WATCH_TOWER
                || !v.getStructure().getOwner().equals(builder)) {
            return Response.err("You can only upgrade your own watch tower");
        }

        builder.removeResource(ResourceType.ORE, 3);
        builder.removeResource(ResourceType.GRAIN, 2);
        bank.returnResource(ResourceType.ORE, 3);
        bank.returnResource(ResourceType.GRAIN, 2);

        v.getStructure().upgrade();

        return Response.ok("Laboratory upgraded successfully");
    }

    @Override
    public Response<DevelopmentCard> buyDevelopmentCard(Player user) {
        if (!user.canBuyDevelopmentCard()) {
            return Response.err("Not enough resources to buy a development card");
        }
        if (cardDeck.isEmpty()) {
            return Response.err("No development cards available");
        }

        user.removeResource(ResourceType.ORE, 1);
        user.removeResource(ResourceType.GRAIN, 1);
        user.removeResource(ResourceType.BANANA, 1);
        bank.returnResource(ResourceType.ORE, 1);
        bank.returnResource(ResourceType.GRAIN, 1);
        bank.returnResource(ResourceType.BANANA, 1);

        DevelopmentCard card = cardDeck.remove(cardDeck.size() - 1);
        user.addCard(card);
        boughtThisTurn.add(card);

        return Response.ok(card, "Development card bought successfully");
    }

    @Override
    public Response<Void> useDevelopmentCard(Player user, DevelopmentCard card) {
        if (!user.equals(getCurrentPlayer())) {
            return Response.err("You can only play development cards on your own turn");
        }
        if (!user.getCards().contains(card)) {
            return Response.err("You do not have that development card");
        }
        if (playedDevCardThisTurn) {
            return Response.err("You can only play at most one development card per turn");
        }
        if (boughtThisTurn.contains(card) && !(card instanceof VictoryPointCard)) {
            return Response.err("You cannot play a development card on the turn you bought it");
        }

        playedDevCardThisTurn = true;
        user.removeCard(card);
        card.applyEffect(this, user);

        return Response.ok("Development card used successfully");
    }

    // ── CardEffectContext — robber mechanics ───────────────────────────────

    @Override
    public Response<Void> movePurpleNimon(Player player, Board b, Hex target) {
        Tile targetTile = b.getTile(target).orElse(null);
        if (targetTile == null) {
            return Response.err("Target tile does not exist");
        }

        Hex currentPosition = b.getPurpleNimonPosition();
        if (currentPosition != null && currentPosition.equals(target)) {
            return Response.err("Purple Nimon is already in that position");
        }

        if (currentPosition != null) {
            b.getTile(currentPosition).ifPresent(tile -> tile.setPurpleNimon(false));
        }
        targetTile.setPurpleNimon(true);

        return Response.ok("Purple Nimon moved successfully");
    }

    @Override
    public Response<ResourceType> robPurpleNimon(Player robber, Player robbed) {
        if (robber.equals(robbed)) {
            return Response.err("You cannot rob yourself");
        }

        int totalResources = robbed.getTotalResourceCount();
        if (totalResources == 0) {
            return Response.err("The player you are trying to rob has no resources");
        }

        List<ResourceType> availableResources = robbed.getAllResources().entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(Map.Entry::getKey)
                .toList();
        ResourceType stolenResource = availableResources.get(random.nextInt(availableResources.size()));
        robbed.removeResource(stolenResource, 1);
        robber.addResource(stolenResource, 1);

        return Response.ok(stolenResource, "Robbed " + stolenResource + " from " + robbed.getName());
    }

    // ── Turn flow ──────────────────────────────────────────────────────────

    @Override
    public Response<Void> endTurn() {
        boughtThisTurn.clear();
        playedDevCardThisTurn = false;
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        turnCounter++;
        return Response.ok("Turn ended. It is now " + players.get(currentPlayerIndex).getName() + "'s turn.");
    }

    @Override
    public Response<Player> checkStatus() {
        Player newRoadHolder = longestRoadHolder;
        int maxRoadLength = 0;
        for (Player p : players) {
            if (p.getRoadLength() > maxRoadLength) {
                maxRoadLength = p.getRoadLength();
            }
        }

        if (maxRoadLength < 5) {
            if (longestRoadHolder != null) {
                longestRoadHolder.removeCard(longestRoadCard);
                longestRoadHolder = null;
            }
        } else {
            List<Player> leaders = new ArrayList<>();
            for (Player p : players) {
                if (p.getRoadLength() == maxRoadLength) {
                    leaders.add(p);
                }
            }

            if (longestRoadHolder == null) {
                if (leaders.size() == 1) {
                    newRoadHolder = leaders.getFirst();
                }
            } else {
                int currentHolderLength = longestRoadHolder.getRoadLength();
                if (currentHolderLength < 5) {
                    if (leaders.size() == 1) {
                        newRoadHolder = leaders.getFirst();
                    } else {
                        newRoadHolder = null;
                    }
                } else if (maxRoadLength > currentHolderLength) {
                    if (leaders.size() == 1) {
                        newRoadHolder = leaders.getFirst();
                    } else {
                        newRoadHolder = null;
                    }
                } else {
                    newRoadHolder = longestRoadHolder;
                }
            }

            if (newRoadHolder != longestRoadHolder) {
                if (longestRoadHolder != null) {
                    longestRoadHolder.removeCard(longestRoadCard);
                }
                longestRoadHolder = newRoadHolder;
                if (longestRoadHolder != null) {
                    longestRoadHolder.addCard(longestRoadCard);
                }
            }
        }

        Player newArmyHolder = largestArmyHolder;
        int maxArmyCount = 0;
        for (Player p : players) {
            if (p.getArmyCount() > maxArmyCount) {
                maxArmyCount = p.getArmyCount();
            }
        }

        if (maxArmyCount < 3) {
            if (largestArmyHolder != null) {
                largestArmyHolder.removeCard(largestArmyCard);
                largestArmyHolder = null;
            }
        } else {
            List<Player> leaders = new ArrayList<>();
            for (Player p : players) {
                if (p.getArmyCount() == maxArmyCount) {
                    leaders.add(p);
                }
            }

            if (largestArmyHolder == null) {
                if (leaders.size() == 1) {
                    newArmyHolder = leaders.getFirst();
                }
            } else {
                int currentHolderArmy = largestArmyHolder.getArmyCount();
                if (currentHolderArmy < 3) {
                    if (leaders.size() == 1) {
                        newArmyHolder = leaders.getFirst();
                    } else {
                        newArmyHolder = null;
                    }
                } else if (maxArmyCount > currentHolderArmy) {
                    if (leaders.size() == 1) {
                        newArmyHolder = leaders.getFirst();
                    } else {
                        newArmyHolder = null;
                    }
                } else {
                    newArmyHolder = largestArmyHolder;
                }
            }

            if (newArmyHolder != largestArmyHolder) {
                if (largestArmyHolder != null) {
                    largestArmyHolder.removeCard(largestArmyCard);
                }
                largestArmyHolder = newArmyHolder;
                if (largestArmyHolder != null) {
                    largestArmyHolder.addCard(largestArmyCard);
                }
            }
        }

        Optional<Player> winner = getWinner();
        if (winner.isPresent()) {
            gameOver = true;
            return Response.ok(winner.get(), winner.get().getName() + " wins the game!");
        }

        return Response.ok("Status checked");
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    public int getTurnCounter() {
        return turnCounter;
    }

    public ConcreteBoard getConcreteBoard() {
        return board;
    }
}
