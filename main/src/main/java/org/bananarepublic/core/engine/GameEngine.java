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

public class GameEngine implements GameCommands, GameEngineView, CardEffectScope {
    private final GameData data;
    private final TurnService turnService;
    private final ConstructionService constructionService;
    private final ProductionService productionService;
    private final DevelopmentCardService developmentCardService;
    private final RobberService robberService;
    private final TradeService tradeService;
    private final AchievementService achievementService;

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

    public GameEngineView view() {
        return this;
    }

    public BotGameView botView() {
        return data;
    }

    public DefaultBoard getConcreteBoard() {
        return data.getConcreteBoard();
    }

    public void restoreTurnState(int currentPlayerIndex, DiceResult dice, boolean markGameOver) {
        data.restoreTurnState(currentPlayerIndex, dice, markGameOver);
    }

    public void restoreAwardHolders(Player longestRoad, Player largestArmy) {
        data.restoreAwardHolders(longestRoad, largestArmy);
    }

    @Override
    public Bank bank() {
        return data.getBank();
    }

    @Override
    public List<Player> getAllPlayers() {
        return data.getAllPlayers();
    }

    public List<Player> getPlayers() {
        return data.getPlayers();
    }

    @Override
    public Bank getBank() {
        return data.getBank();
    }

    @Override
    public Board getBoard() {
        return data.getBoard();
    }

    @Override
    public Player getCurrentPlayer() {
        return turnService.getCurrentPlayer();
    }

    @Override
    public int getCurrentPlayerIndex() {
        return turnService.getCurrentPlayerIndex();
    }

    @Override
    public int getTurnCounter() {
        return turnService.getTurnCounter();
    }

    @Override
    public boolean isSetupPhase() {
        return turnService.isSetupPhase();
    }

    @Override
    public boolean isGameOver() {
        return turnService.isGameOver();
    }

    @Override
    public Optional<Player> getWinner() {
        return turnService.getWinner();
    }

    @Override
    public Optional<Player> getPlayerById(int id) {
        return data.getPlayerById(id);
    }

    @Override
    public DiceResult getDiceResult() {
        return data.getDiceResult();
    }

    @Override
    public boolean isTradePhase() {
        return data.isTradePhase();
    }

    @Override
    public Optional<Player> getLongestRoadHolder() {
        return achievementService.getLongestRoadHolder();
    }

    @Override
    public Optional<Player> getLargestArmyHolder() {
        return achievementService.getLargestArmyHolder();
    }

    @Override
    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return developmentCardService.getDevelopmentCardDeck();
    }

    public List<DevelopmentCard> getCardDeck() {
        return data.getCardDeck();
    }

    @Override
    public boolean hasPendingSetupRoad() {
        return data.hasPendingSetupRoad();
    }

    @Override
    public Collection<Vertex> getValidPostPlacements(Player player) {
        return constructionService.getValidPostPlacements(player);
    }

    @Override
    public Collection<Edge> getValidRoadPlacements(Player player) {
        return constructionService.getValidRoadPlacements(player);
    }

    @Override
    public Collection<Vertex> getValidLabPlacements(Player player) {
        return constructionService.getValidLabPlacements(player);
    }

    @Override
    public Collection<Vertex> getValidInitialPlacements() {
        return constructionService.getValidInitialPlacements();
    }

    @Override
    public Response<DiceResult> rollDice() {
        Response<DiceResult> response = productionService.rollDice();
        if (response.isSuccess()) {
            data.setRolledThisTurn(true);
        }
        return response;
    }

    @Override
    public Response<DiceResult> rollDice(int d1, int d2) {
        Response<DiceResult> response = productionService.rollDice(d1, d2);
        if (response.isSuccess()) {
            data.setRolledThisTurn(true);
        }
        return response;
    }

    @Override
    public Response<Void> gatherResource(int diceNumber, Board board) {
        return productionService.gatherResource(diceNumber, board);
    }

    @Override
    public Response<Void> buildRoad(Player builder, Board board, Edge edge, Bank bank) {
        return constructionService.buildRoad(builder, board, edge, bank);
    }

    @Override
    public Response<Void> buildWatchTower(Player builder, Board board, Vertex vertex, Bank bank) {
        return constructionService.buildWatchTower(builder, board, vertex, bank);
    }

    @Override
    public Response<Void> upgradeLab(Player builder, Board board, Vertex vertex) {
        return constructionService.upgradeLab(builder, board, vertex);
    }

    @Override
    public Response<DevelopmentCard> buyDevelopmentCard(Player user) {
        return developmentCardService.buyDevelopmentCard(user);
    }

    @Override
    public Response<Void> useDevelopmentCard(Player user, DevelopmentCard card) {
        return developmentCardService.useDevelopmentCard(user, card);
    }

    @Override
    public Response<Void> endTurn() {
        Response<Void> response = turnService.endTurn();
        if (response.isSuccess()) {
            data.setRolledThisTurn(false);
        }
        return response;
    }

    @Override
    public Response<Player> checkStatus() {
        return turnService.checkStatus();
    }

    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        return tradeService.offerTrade(proposer, trade);
    }

    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        return tradeService.offerTrade(proposer, trade, bank);
    }

    @Override
    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        return tradeService.counterTrade(originalProposer, counter, proposer);
    }

    @Override
    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        return tradeService.acceptTrade(acceptor, trade);
    }

    @Override
    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        return tradeService.acceptTrade(acceptor, trade);
    }

    @Override
    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        return tradeService.rejectTrade(proposer, trade);
    }

    @Override
    public Response<Void> movePurpleNimon(Player player, Board board, Hex target) {
        return robberService.movePurpleNimon(player, board, target);
    }

    @Override
    public Response<ResourceType> robPurpleNimon(Player robber, Player robbed) {
        return robberService.robPurpleNimon(robber, robbed);
    }

    @Override
    public void updateAchievements() {
        achievementService.updateAchievements();
    }

    @Override
    public void addDevelopmentCardToDeck(DevelopmentCard card) {
        data.getCardDeck().add(card);
    }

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

    private Optional<Player> findPlayerByName(String name) {
        return data.getPlayers().stream().filter(player -> player.getName().equals(name)).findFirst();
    }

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
