package org.bananarepublic.core.engine;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.plugin.bot.command.BankTradeCommand;
import org.bananarepublic.api.plugin.bot.command.BotCommand;
import org.bananarepublic.api.plugin.bot.BotGameView;
import org.bananarepublic.api.plugin.bot.BotTurnPlan;
import org.bananarepublic.api.plugin.bot.command.BuildPostCommand;
import org.bananarepublic.api.plugin.bot.command.BuildRoadCommand;
import org.bananarepublic.api.plugin.bot.command.BuyDevelopmentCardCommand;
import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.plugin.bot.command.EndTurnCommand;
import org.bananarepublic.api.engine.GameCommands;
import org.bananarepublic.api.engine.GameEngineView;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.plugin.bot.PlayerStrategy;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.api.plugin.bot.command.RollDiceCommand;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.service.achievement.AchievementService;
import org.bananarepublic.core.service.card.DevelopmentCardService;
import org.bananarepublic.core.service.construction.ConstructionService;
import org.bananarepublic.core.service.production.ProductionService;
import org.bananarepublic.core.service.robber.RobberService;
import org.bananarepublic.core.service.trade.TradeService;
import org.bananarepublic.core.service.turn.TurnService;
import org.bananarepublic.core.setup.StartingOrderResolver;

/**
 * GameEngine represents the Game engine class.
 */
public class GameEngine implements GameCommands, GameEngineView, CardEffectScope {
    /**
     * The data.
     */
    private final GameData data;
    /**
     * The turn service.
     */
    private final TurnService turnService;
    /**
     * The construction service.
     */
    private final ConstructionService constructionService;
    /**
     * The production service.
     */
    private final ProductionService productionService;
    /**
     * The development card service.
     */
    private final DevelopmentCardService developmentCardService;
    /**
     * The robber service.
     */
    private final RobberService robberService;
    /**
     * The trade service.
     */
    private final TradeService tradeService;
    /**
     * The achievement service.
     */
    private final AchievementService achievementService;

    /**
     * Constructs a new GameEngine.
     *
     * @param data                   the data
     * @param turnService            the turn service
     * @param constructionService    the construction service
     * @param productionService      the production service
     * @param developmentCardService the development card service
     * @param robberService          the robber service
     * @param tradeService           the trade service
     * @param achievementService     the achievement service
     */
    GameEngine(
            GameData data,
            TurnService turnService,
            ConstructionService constructionService,
            ProductionService productionService,
            DevelopmentCardService developmentCardService,
            RobberService robberService,
            TradeService tradeService,
            AchievementService achievementService) {
        this.data = data;
        this.turnService = turnService;
        this.constructionService = constructionService;
        this.productionService = productionService;
        this.developmentCardService = developmentCardService;
        this.robberService = robberService;
        this.tradeService = tradeService;
        this.achievementService = achievementService;
    }

    /**
     * View.
     *
     * @return the view value
     */
    public GameEngineView view() {
        return this;
    }

    /**
     * Bot view.
     *
     * @return the bot view value
     */
    public BotGameView botView() {
        return data;
    }

    /**
     * Returns the dice rolls used to determine the initial setup turn order.
     *
     * @return starting roll history
     */
    public List<StartingOrderResolver.PlayerRoll> getStartingRollHistory() {
        return data.getStartingRollHistory();
    }

    /**
     * Gets the concrete board.
     *
     * @return the get concrete board value
     */
    public DefaultBoard getConcreteBoard() {
        return data.getConcreteBoard();
    }

    /**
     * Restore turn state.
     *
     * @param currentPlayerIndex the current player index
     * @param dice               the dice
     * @param markGameOver       the mark game over
     */
    public void restoreTurnState(int currentPlayerIndex, DiceResult dice, boolean markGameOver) {
        data.restoreTurnState(currentPlayerIndex, dice, markGameOver);
    }

    /**
     * Restore award holders.
     *
     * @param longestRoad the longest road
     * @param largestArmy the largest army
     */
    public void restoreAwardHolders(Player longestRoad, Player largestArmy) {
        data.restoreAwardHolders(longestRoad, largestArmy);
    }

    /**
     * Bank.
     *
     * @return the bank value
     */
    @Override
    public Bank bank() {
        return data.getBank();
    }

    /**
     * Gets the all players.
     *
     * @return the get all players value
     */
    @Override
    public List<Player> getAllPlayers() {
        return data.getAllPlayers();
    }

    /**
     * Gets the players.
     *
     * @return the get players value
     */
    public List<Player> getPlayers() {
        return data.getPlayers();
    }

    /**
     * Gets the bank.
     *
     * @return the get bank value
     */
    @Override
    public Bank getBank() {
        return data.getBank();
    }

    /**
     * Gets the board.
     *
     * @return the get board value
     */
    @Override
    public Board getBoard() {
        return data.getBoard();
    }

    /**
     * Gets the current player.
     *
     * @return the get current player value
     */
    @Override
    public Player getCurrentPlayer() {
        return turnService.getCurrentPlayer();
    }

    /**
     * Gets the current player index.
     *
     * @return the get current player index value
     */
    @Override
    public int getCurrentPlayerIndex() {
        return turnService.getCurrentPlayerIndex();
    }

    /**
     * Gets the turn counter.
     *
     * @return the get turn counter value
     */
    @Override
    public int getTurnCounter() {
        return turnService.getTurnCounter();
    }

    /**
     * Checks if the setup phase.
     *
     * @return the is setup phase value
     */
    @Override
    public boolean isSetupPhase() {
        return turnService.isSetupPhase();
    }

    /**
     * Checks if the game over.
     *
     * @return the is game over value
     */
    @Override
    public boolean isGameOver() {
        return turnService.isGameOver();
    }

    /**
     * Gets the winner.
     *
     * @return the get winner value
     */
    @Override
    public Optional<Player> getWinner() {
        return turnService.getWinner();
    }

    /**
     * Gets the player by id.
     *
     * @param id the id
     * @return the get player by id value
     */
    @Override
    public Optional<Player> getPlayerById(int id) {
        return data.getPlayerById(id);
    }

    /**
     * Gets the dice result.
     *
     * @return the get dice result value
     */
    @Override
    public DiceResult getDiceResult() {
        return data.getDiceResult();
    }

    /**
     * Checks if the trade phase.
     *
     * @return the is trade phase value
     */
    @Override
    public boolean isTradePhase() {
        return data.isTradePhase();
    }

    /**
     * Gets the longest road holder.
     *
     * @return the get longest road holder value
     */
    @Override
    public Optional<Player> getLongestRoadHolder() {
        return achievementService.getLongestRoadHolder();
    }

    /**
     * Gets the largest army holder.
     *
     * @return the get largest army holder value
     */
    @Override
    public Optional<Player> getLargestArmyHolder() {
        return achievementService.getLargestArmyHolder();
    }

    /**
     * Gets the development card deck.
     *
     * @return the get development card deck value
     */
    @Override
    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return developmentCardService.getDevelopmentCardDeck();
    }

    /**
     * Gets the card deck.
     *
     * @return the get card deck value
     */
    public List<DevelopmentCard> getCardDeck() {
        return data.getCardDeck();
    }

    /**
     * Checks if the pending setup road.
     *
     * @return the has pending setup road value
     */
    @Override
    public boolean hasPendingSetupRoad() {
        return data.hasPendingSetupRoad();
    }

    /**
     * Gets the valid post placements.
     *
     * @param player the player
     * @return the get valid post placements value
     */
    @Override
    public Collection<Vertex> getValidPostPlacements(Player player) {
        return constructionService.getValidPostPlacements(player);
    }

    /**
     * Gets the valid road placements.
     *
     * @param player the player
     * @return the get valid road placements value
     */
    @Override
    public Collection<Edge> getValidRoadPlacements(Player player) {
        return constructionService.getValidRoadPlacements(player);
    }

    /**
     * Gets the valid lab placements.
     *
     * @param player the player
     * @return the get valid lab placements value
     */
    @Override
    public Collection<Vertex> getValidLabPlacements(Player player) {
        return constructionService.getValidLabPlacements(player);
    }

    /**
     * Gets the valid initial placements.
     *
     * @return the get valid initial placements value
     */
    @Override
    public Collection<Vertex> getValidInitialPlacements() {
        return constructionService.getValidInitialPlacements();
    }

    /**
     * Roll dice.
     *
     * @return the roll dice value
     */
    @Override
    public Response<DiceResult> rollDice() {
        Response<DiceResult> response = productionService.rollDice();
        if (response.isSuccess()) {
            data.setRolledThisTurn(true);
        }
        return response;
    }

    /**
     * Roll dice.
     *
     * @param d1 the d1
     * @param d2 the d2
     * @return the roll dice value
     */
    @Override
    public Response<DiceResult> rollDice(int d1, int d2) {
        Response<DiceResult> response = productionService.rollDice(d1, d2);
        if (response.isSuccess()) {
            data.setRolledThisTurn(true);
        }
        return response;
    }

    /**
     * Gather resource.
     *
     * @param diceNumber the dice number
     * @param board      the board
     * @return the gather resource value
     */
    @Override
    public Response<Void> gatherResource(int diceNumber, Board board) {
        return productionService.gatherResource(diceNumber, board);
    }

    /**
     * Build road.
     *
     * @param builder the builder
     * @param board   the board
     * @param edge    the edge
     * @param bank    the bank
     * @return the build road value
     */
    @Override
    public Response<Void> buildRoad(Player builder, Board board, Edge edge, Bank bank) {
        return constructionService.buildRoad(builder, board, edge, bank);
    }

    /**
     * Build road without charging resources (for Road Building card).
     *
     * @param builder the builder
     * @param board   the board
     * @param edge    the edge
     * @param bank    the bank
     * @param charge  whether to charge resources
     * @return the build road value
     */
    @Override
    public Response<Void> buildRoad(Player builder, Board board, Edge edge, Bank bank, boolean charge) {
        return constructionService.buildRoad(builder, board, edge, bank, charge);
    }

    /**
     * Build watch tower.
     *
     * @param builder the builder
     * @param board   the board
     * @param vertex  the vertex
     * @param bank    the bank
     * @return the build watch tower value
     */
    @Override
    public Response<Void> buildWatchTower(Player builder, Board board, Vertex vertex, Bank bank) {
        return constructionService.buildWatchTower(builder, board, vertex, bank);
    }

    /**
     * Upgrade lab.
     *
     * @param builder the builder
     * @param board   the board
     * @param vertex  the vertex
     * @return the upgrade lab value
     */
    @Override
    public Response<Void> upgradeLab(Player builder, Board board, Vertex vertex) {
        return constructionService.upgradeLab(builder, board, vertex);
    }

    /**
     * Buy development card.
     *
     * @param user the user
     * @return the buy development card value
     */
    @Override
    public Response<DevelopmentCard> buyDevelopmentCard(Player user) {
        return developmentCardService.buyDevelopmentCard(user);
    }

    /**
     * Use development card.
     *
     * @param user the user
     * @param card the card
     * @return the use development card value
     */
    @Override
    public Response<Void> useDevelopmentCard(Player user, DevelopmentCard card) {
        return developmentCardService.useDevelopmentCard(user, card);
    }

    /**
     * End turn.
     *
     * @return the end turn value
     */
    @Override
    public Response<Void> endTurn() {
        Response<Void> response = turnService.endTurn();
        if (response.isSuccess()) {
            data.setRolledThisTurn(false);
        }
        return response;
    }

    /**
     * Check status.
     *
     * @return the check status value
     */
    @Override
    public Response<Player> checkStatus() {
        return turnService.checkStatus();
    }

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @return the offer trade value
     */
    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        return tradeService.offerTrade(proposer, trade);
    }

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @param bank     the bank
     * @return the offer trade value
     */
    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        return tradeService.offerTrade(proposer, trade, bank);
    }

    /**
     * Counter trade.
     *
     * @param originalProposer the original proposer
     * @param counter          the counter
     * @param proposer         the proposer
     * @return the counter trade value
     */
    @Override
    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        return tradeService.counterTrade(originalProposer, counter, proposer);
    }

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade    the trade
     * @return the accept trade value
     */
    @Override
    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        return tradeService.acceptTrade(acceptor, trade);
    }

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade    the trade
     * @return the accept trade value
     */
    @Override
    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        return tradeService.acceptTrade(acceptor, trade);
    }

    /**
     * Reject trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @return the reject trade value
     */
    @Override
    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        return tradeService.rejectTrade(proposer, trade);
    }

    /**
     * Move purple nimon.
     *
     * @param player the player
     * @param board  the board
     * @param target the target
     * @return the move purple nimon value
     */
    @Override
    public Response<Void> movePurpleNimon(Player player, Board board, Hex target) {
        return robberService.movePurpleNimon(player, board, target);
    }

    /**
     * Rob purple nimon.
     *
     * @param robber the robber
     * @param robbed the robbed
     * @return the rob purple nimon value
     */
    @Override
    public Response<ResourceType> robPurpleNimon(Player robber, Player robbed) {
        return robberService.robPurpleNimon(robber, robbed);
    }

    /**
     * Update achievements.
     */
    @Override
    public void updateAchievements() {
        achievementService.updateAchievements();
    }

    /**
     * Add development card to deck.
     *
     * @param card the card
     */
    @Override
    public void addDevelopmentCardToDeck(DevelopmentCard card) {
        data.getCardDeck().add(card);
    }

    /**
     * Discard resources.
     *
     * @param player    the player
     * @param resources the resources
     * @return the discard resources value
     */
    public Response<Void> discardResources(Player player, Map<ResourceType, Integer> resources) {
        if (player == null) {
            return Response.err("Discard player is required");
        }
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            int amount = entry.getValue() == null ? 0 : entry.getValue();
            if (amount < 0) {
                return Response.err("Discard quantities cannot be negative");
            }
            if (player.getResourceCount(entry.getKey()) < amount) {
                return Response.err(player.getName() + " does not have enough " + entry.getKey());
            }
        }
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            int amount = entry.getValue() == null ? 0 : entry.getValue();
            if (amount > 0) {
                player.removeResource(entry.getKey(), amount);
                getBank().returnResource(entry.getKey(), amount);
            }
        }
        return Response.ok("Resources discarded successfully");
    }

    /**
     * Exchange resources by name.
     *
     * @param proposerName  the proposer name
     * @param responderName the responder name
     * @param offer         the offer
     * @param want          the want
     * @return the exchange resources by name value
     */
    public Response<Void> exchangeResourcesByName(
            String proposerName,
            String responderName,
            Map<ResourceType, Integer> offer,
            Map<ResourceType, Integer> want) {
        Player proposer = findPlayerByName(proposerName).orElse(null);
        Player responder = findPlayerByName(responderName).orElse(null);
        if (proposer == null || responder == null) {
            return Response.err("Trade participants could not be found");
        }
        Response<Void> validation = validateCanPay(proposer, offer);
        if (!validation.isSuccess()) {
            return validation;
        }
        validation = validateCanPay(responder, want);
        if (!validation.isSuccess()) {
            return validation;
        }
        for (Map.Entry<ResourceType, Integer> entry : offer.entrySet()) {
            int amount = entry.getValue() == null ? 0 : entry.getValue();
            if (amount > 0) {
                proposer.removeResource(entry.getKey(), amount);
                responder.addResource(entry.getKey(), amount);
            }
        }
        for (Map.Entry<ResourceType, Integer> entry : want.entrySet()) {
            int amount = entry.getValue() == null ? 0 : entry.getValue();
            if (amount > 0) {
                responder.removeResource(entry.getKey(), amount);
                proposer.addResource(entry.getKey(), amount);
            }
        }
        return Response.ok("Trade accepted and executed successfully");
    }

    /**
     * Find player by name.
     *
     * @param name the name
     * @return the find player by name value
     */
    private Optional<Player> findPlayerByName(String name) {
        return data.getPlayers().stream().filter(player -> player.getName().equals(name)).findFirst();
    }

    /**
     * Validate can pay.
     *
     * @param player    the player
     * @param resources the resources
     * @return the validate can pay value
     */
    private Response<Void> validateCanPay(Player player, Map<ResourceType, Integer> resources) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            int amount = entry.getValue() == null ? 0 : entry.getValue();
            if (amount < 0) {
                return Response.err("Trade quantities cannot be negative");
            }
            if (player.getResourceCount(entry.getKey()) < amount) {
                return Response.err(player.getName() + " does not have enough " + entry.getKey());
            }
        }
        return Response.ok("Player can pay");
    }

    /**
     * Execute bot turn.
     *
     * @param strategy the strategy
     * @return the execute bot turn value
     */
    public Response<Void> executeBotTurn(PlayerStrategy strategy) {
        BotTurnPlan plan = strategy.chooseTurn(botView());
        if (plan == null) {
            return Response.err("Bot returned no turn plan");
        }
        for (BotCommand command : plan.commands()) {
            Response<Void> response = executeBotCommand(command);
            if (!response.isSuccess()) {
                return response;
            }
        }
        return Response.ok("Bot turn executed");
    }

    /**
     * Execute bot command.
     *
     * @param command the command
     * @return the execute bot command value
     */
    private Response<Void> executeBotCommand(BotCommand command) {
        if (command instanceof RollDiceCommand) {
            Response<DiceResult> roll = rollDice();
            if (!roll.isSuccess()) {
                return Response.err(roll.message());
            }
            DiceResult dice = roll.getValue().orElse(getDiceResult());
            if (dice.total() != 7) {
                return gatherResource(dice.total(), getBoard());
            }
            return Response.ok("Bot rolled 7; Purple Nimon must be resolved");
        }
        if (command instanceof EndTurnCommand) {
            Response<Void> ended = endTurn();
            if (ended.isSuccess()) {
                checkStatus();
            }
            return ended;
        }
        if (command instanceof BuyDevelopmentCardCommand) {
            Response<DevelopmentCard> bought = buyDevelopmentCard(getCurrentPlayer());
            return bought.isSuccess() ? Response.ok(bought.message()) : Response.err(bought.message());
        }
        if (command instanceof BankTradeCommand bankTrade) {
            return acceptTrade(getBank(), bankTrade.trade());
        }
        if (command instanceof BuildPostCommand buildPost) {
            Vertex vertex = getConcreteBoard().getVertexById(buildPost.vertexId());
            if (vertex == null) {
                return Response.err("Bot requested unknown vertex: " + buildPost.vertexId());
            }
            return buildWatchTower(getCurrentPlayer(), getBoard(), vertex, getBank());
        }
        if (command instanceof BuildRoadCommand buildRoad) {
            Vertex start = getConcreteBoard().getVertexById(buildRoad.startVertexId());
            Vertex end = getConcreteBoard().getVertexById(buildRoad.endVertexId());
            if (start == null || end == null) {
                return Response.err("Bot requested unknown road endpoints");
            }
            Edge edge = getConcreteBoard().getEdges().stream()
                    .filter(candidate -> {
                        List<Vertex> endpoints = getConcreteBoard().getEndpoints(candidate);
                        return endpoints.size() == 2
                                && ((endpoints.get(0).equals(start) && endpoints.get(1).equals(end))
                                        || (endpoints.get(0).equals(end) && endpoints.get(1).equals(start)));
                    })
                    .findFirst()
                    .orElse(null);
            if (edge == null) {
                return Response.err("Bot requested a road between non-adjacent vertices");
            }
            return buildRoad(getCurrentPlayer(), getBoard(), edge, getBank());
        }
        return Response.err("Unsupported bot command: " + command.getClass().getSimpleName());
    }
}
