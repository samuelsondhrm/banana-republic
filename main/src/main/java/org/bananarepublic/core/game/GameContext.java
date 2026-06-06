package org.bananarepublic.core.game;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.model.Bank;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.DiceResult;
import org.bananarepublic.api.model.GameSetup;
import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.model.TradeOffer;
import org.bananarepublic.api.model.TradeState;
import org.bananarepublic.api.game.Achievement;
import org.bananarepublic.api.game.Construction;
import org.bananarepublic.api.game.DevelopmentCardAction;
import org.bananarepublic.api.game.Production;
import org.bananarepublic.api.game.Robber;
import org.bananarepublic.api.game.Turn;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.model.ConcreteBank;
import org.bananarepublic.core.model.SpecialCard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class GameContext implements GameState, GameContextState {
    private final ConcreteBoard board;
    private final List<Player> players;
    private final Bank bank;
    private final List<DevelopmentCard> cardDeck;
    private final Random random = new Random();

    private final SpecialCard longestRoadCard = new SpecialCard(SpecialCard.Type.LONGEST_ROAD);
    private final SpecialCard largestArmyCard = new SpecialCard(SpecialCard.Type.LARGEST_ARMY);
    private Player longestRoadHolder = null;
    private Player largestArmyHolder = null;

    private int currentPlayerIndex = 0;
    private int turnCounter = 0;
    private boolean gameOver = false;
    private DiceResult lastDiceResult = new DiceResult(0, 0);

    private Setup setup = null;
    private final List<DevelopmentCard> boughtThisTurn = new ArrayList<>();
    private boolean playedDevCardThisTurn = false;
    private boolean rolledThisTurn = false;

    // Delegate slices
    private final Turn turnDelegate;
    private final Construction constructionDelegate;
    private final Production productionDelegate;
    private final DevelopmentCardAction developmentCardActionDelegate;
    private final Robber robberDelegate;
    private final Achievement achievementDelegate;
    private final TradeState tradeDelegate;

    // TODO: DESIGN FIX
    // Problem: DIP Violation
    // Jujur agak ngaco ini GameContext initialize turnDelegate dll, tapi turn
    // megang GameContext juga
    // Mending jangan gini bg, displit bener aja: data sendiri, behavior sendiri

    // Split gini ja: GameData (pure data class, define di plugin API, bisa buat
    // interface kl perlu)
    // Data pegang board, players, bank, cardHolder, etc.
    // sama data global lain yg dirasa perlu terdefinisi di plugin API
    // Signature bisa pake builder pattern:
    // GameData.buildBoard().buildPlayer().buildBank etc.
    // Dia ngasih method yg getA getB getC etc.

    // All delegates nerima/depends on GameData, jadi bisa dapet getter/setter
    // Signature jadinya misal ConcreteTurn(GameData data);
    // GameContext jadinya ga nge hardcode new ConcreteTrade() etc. tapi accept itu
    // bisa pake GameContext(Construction c, ...) atau pake builder pattern juga
    // biar ga ribet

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

        // Instantiate concrete delegates
        this.achievementDelegate = new ConcreteAchievement(this);
        this.turnDelegate = new ConcreteTurn(this, this.achievementDelegate);
        this.constructionDelegate = new ConcreteConstruction(this);
        this.productionDelegate = new ConcreteProduction(this);
        this.developmentCardActionDelegate = new ConcreteDevelopmentCardAction(this, this);
        this.robberDelegate = new ConcreteRobber(this);
        this.tradeDelegate = new ConcreteTrade(this);
    }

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

        // Instantiate concrete delegates
        this.achievementDelegate = new ConcreteAchievement(this);
        this.turnDelegate = new ConcreteTurn(this, this.achievementDelegate);
        this.constructionDelegate = new ConcreteConstruction(this);
        this.productionDelegate = new ConcreteProduction(this);
        this.developmentCardActionDelegate = new ConcreteDevelopmentCardAction(this, this);
        this.robberDelegate = new ConcreteRobber(this);
        this.tradeDelegate = new ConcreteTrade(this);
    }

    public void restoreTurnState(int currentPlayerIndex, DiceResult dice, boolean markGameOver) {
        if (currentPlayerIndex >= 0 && currentPlayerIndex < players.size()) {
            this.currentPlayerIndex = currentPlayerIndex;
            for (int i = 0; i < players.size(); i++) {
                players.get(i).setActive(i == currentPlayerIndex);
            }
        }
        this.lastDiceResult = dice;
        this.rolledThisTurn = (dice != null && dice.total() > 0);
        this.gameOver = markGameOver;
    }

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

    // --- GameContextState Getters & Setters ---

    @Override
    public ConcreteBoard getConcreteBoard() {
        return board;
    }

    @Override
    public List<Player> getPlayers() {
        return players;
    }

    @Override
    public Bank getBank() {
        return bank;
    }

    @Override
    public List<DevelopmentCard> getCardDeck() {
        return cardDeck;
    }

    @Override
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    @Override
    public void setCurrentPlayerIndex(int index) {
        this.currentPlayerIndex = index;
    }

    @Override
    public int getTurnCounter() {
        return turnCounter;
    }

    @Override
    public void setTurnCounter(int counter) {
        this.turnCounter = counter;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    @Override
    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    @Override
    public DiceResult getLastDiceResult() {
        return lastDiceResult;
    }

    @Override
    public void setLastDiceResult(DiceResult result) {
        this.lastDiceResult = result;
    }

    @Override
    public Setup getSetup() {
        return setup;
    }

    @Override
    public void setSetup(Setup setup) {
        this.setup = setup;
    }

    @Override
    public List<DevelopmentCard> getBoughtThisTurn() {
        return boughtThisTurn;
    }

    @Override
    public boolean isPlayedDevCardThisTurn() {
        return playedDevCardThisTurn;
    }

    @Override
    public void setPlayedDevCardThisTurn(boolean played) {
        this.playedDevCardThisTurn = played;
    }

    @Override
    public Player getRawLongestRoadHolder() {
        return longestRoadHolder;
    }

    @Override
    public void setRawLongestRoadHolder(Player player) {
        this.longestRoadHolder = player;
    }

    @Override
    public Player getRawLargestArmyHolder() {
        return largestArmyHolder;
    }

    @Override
    public void setRawLargestArmyHolder(Player player) {
        this.largestArmyHolder = player;
    }

    @Override
    public SpecialCard getLongestRoadCard() {
        return longestRoadCard;
    }

    @Override
    public SpecialCard getLargestArmyCard() {
        return largestArmyCard;
    }

    @Override
    public Random getRandom() {
        return random;
    }

    // --- GameState Interface Delegates ---

    @Override
    public Player getCurrentPlayer() {
        return turnDelegate.getCurrentPlayer();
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
        return turnDelegate.isSetupPhase();
    }

    @Override
    public Optional<Player> getWinner() {
        return turnDelegate.getWinner();
    }

    @Override
    public Optional<Player> getLongestRoadHolder() {
        return achievementDelegate.getLongestRoadHolder();
    }

    @Override
    public Optional<Player> getLargestArmyHolder() {
        return achievementDelegate.getLargestArmyHolder();
    }

    @Override
    public Collection<Vertex> getValidPostPlacements(Player player) {
        return constructionDelegate.getValidPostPlacements(player);
    }

    @Override
    public Collection<Edge> getValidRoadPlacements(Player player) {
        return constructionDelegate.getValidRoadPlacements(player);
    }

    @Override
    public Collection<Vertex> getValidLabPlacements(Player player) {
        return constructionDelegate.getValidLabPlacements(player);
    }

    @Override
    public Collection<Vertex> getValidInitialPlacements() {
        return constructionDelegate.getValidInitialPlacements();
    }

    @Override
    public Response<DiceResult> rollDice() {
        Response<DiceResult> res = productionDelegate.rollDice();
        if (res.isSuccess()) {
            this.rolledThisTurn = true;
        }
        return res;
    }

    @Override
    public Response<DiceResult> rollDice(int d1, int d2) {
        Response<DiceResult> res = productionDelegate.rollDice(d1, d2);
        if (res.isSuccess()) {
            this.rolledThisTurn = true;
        }
        return res;
    }

    @Override
    public Response<Void> gatherResource(int diceNumber, Board board) {
        return productionDelegate.gatherResource(diceNumber, board);
    }

    @Override
    public Response<Void> buildRoad(Player builder, Board b, Edge e, Bank bank) {
        return constructionDelegate.buildRoad(builder, b, e, bank);
    }

    @Override
    public Response<Void> buildWatchTower(Player builder, Board b, Vertex v, Bank bank) {
        return constructionDelegate.buildWatchTower(builder, b, v, bank);
    }

    @Override
    public Response<Void> upgradeLab(Player builder, Board b, Vertex v) {
        return constructionDelegate.upgradeLab(builder, b, v);
    }

    @Override
    public Response<DevelopmentCard> buyDevelopmentCard(Player user) {
        return developmentCardActionDelegate.buyDevelopmentCard(user);
    }

    @Override
    public Response<Void> useDevelopmentCard(Player user, DevelopmentCard card) {
        return developmentCardActionDelegate.useDevelopmentCard(user, card);
    }

    @Override
    public Response<Void> endTurn() {
        Response<Void> res = turnDelegate.endTurn();
        if (res.isSuccess()) {
            this.rolledThisTurn = false;
        }
        return res;
    }

    @Override
    public Response<Player> checkStatus() {
        return turnDelegate.checkStatus();
    }

    // --- TradeState Interface Delegates ---

    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        return tradeDelegate.offerTrade(proposer, trade);
    }

    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        return tradeDelegate.offerTrade(proposer, trade, bank);
    }

    @Override
    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        return tradeDelegate.counterTrade(originalProposer, counter, proposer);
    }

    @Override
    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        return tradeDelegate.acceptTrade(acceptor, trade);
    }

    @Override
    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        return tradeDelegate.acceptTrade(acceptor, trade);
    }

    @Override
    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        return tradeDelegate.rejectTrade(proposer, trade);
    }

    // --- CardEffectContext Interface Delegates ---

    @Override
    public List<Player> getAllPlayers() {
        return players;
    }

    @Override
    public Board getBoard() {
        return board;
    }

    @Override
    public Response<Void> movePurpleNimon(Player player, Board board, Hex target) {
        return robberDelegate.movePurpleNimon(player, board, target);
    }

    @Override
    public Response<ResourceType> robPurpleNimon(Player robber, Player robbed) {
        return robberDelegate.robPurpleNimon(robber, robbed);
    }

    @Override
    public void updateAchievements() {
        achievementDelegate.updateAchievements();
    }

    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return cardDeck;
    }

    @Override
    public boolean isTradePhase() {
        return rolledThisTurn && !isSetupPhase() && !isGameOver();
    }
}
