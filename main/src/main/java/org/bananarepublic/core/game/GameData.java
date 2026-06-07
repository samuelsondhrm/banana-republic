package org.bananarepublic.core.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.model.Bank;
import org.bananarepublic.api.model.BotGameView;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.DiceResult;
import org.bananarepublic.api.model.GameEngineView;
import org.bananarepublic.api.model.GameSetup;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.model.ConcreteBank;
import org.bananarepublic.core.model.SpecialCard;

public class GameData implements GameEngineView, BotGameView {
    private final ConcreteBoard board;
    private final List<Player> players;
    private final Bank bank;
    private final List<DevelopmentCard> cardDeck;
    private final Random random;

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

    GameData(GameSetup initializer) {
        this.board = new ConcreteBoard(initializer.setupBoardGenerator());
        this.players = new ArrayList<>(initializer.setupPlayers(this.board));
        this.bank = new ConcreteBank();
        this.cardDeck = new ArrayList<>(initializer.setupDevelopmentCards());
        this.random = new Random();
        initializeSetupOrder();
    }

    GameData(ConcreteBoard board, List<Player> players, ConcreteBank bank, List<DevelopmentCard> deck) {
        this.board = board;
        this.players = new ArrayList<>(players);
        this.bank = bank;
        this.cardDeck = new ArrayList<>(deck);
        this.random = new Random();
    }

    private void initializeSetupOrder() {
        if (players.isEmpty()) {
            return;
        }
        List<Integer> order = new ArrayList<>();
        for (Player player : players) {
            order.add(player.getId());
        }
        for (int i = players.size() - 1; i >= 0; i--) {
            order.add(players.get(i).getId());
        }
        setup = new Setup(order);
        int firstId = setup.getCurrentPlayerID();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getId() == firstId) {
                currentPlayerIndex = i;
                break;
            }
        }
    }

    public void restoreTurnState(int currentPlayerIndex, DiceResult dice, boolean markGameOver) {
        if (currentPlayerIndex >= 0 && currentPlayerIndex < players.size()) {
            this.currentPlayerIndex = currentPlayerIndex;
            for (int i = 0; i < players.size(); i++) {
                players.get(i).setActive(i == currentPlayerIndex);
            }
        }
        this.lastDiceResult = dice;
        this.rolledThisTurn = dice != null && dice.total() > 0;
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

    public ConcreteBoard getConcreteBoard() {
        return board;
    }

    public List<Player> getPlayers() {
        return players;
    }

    @Override
    public List<Player> getAllPlayers() {
        return players;
    }

    @Override
    public Bank getBank() {
        return bank;
    }

    public List<DevelopmentCard> getCardDeck() {
        return cardDeck;
    }

    @Override
    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return cardDeck;
    }

    @Override
    public Board getBoard() {
        return board;
    }

    @Override
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    @Override
    public Optional<Player> getPlayerById(int id) {
        return players.stream().filter(player -> player.getId() == id).findFirst();
    }

    @Override
    public DiceResult getDiceResult() {
        return lastDiceResult;
    }

    @Override
    public boolean isTradePhase() {
        return rolledThisTurn && !isSetupPhase() && !isGameOver();
    }

    @Override
    public Optional<Player> getLongestRoadHolder() {
        return Optional.ofNullable(longestRoadHolder);
    }

    @Override
    public Optional<Player> getLargestArmyHolder() {
        return Optional.ofNullable(largestArmyHolder);
    }

    @Override
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    void setCurrentPlayerIndex(int index) {
        this.currentPlayerIndex = index;
    }

    @Override
    public int getTurnCounter() {
        return turnCounter;
    }

    void setTurnCounter(int counter) {
        this.turnCounter = counter;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    DiceResult getLastDiceResult() {
        return lastDiceResult;
    }

    void setLastDiceResult(DiceResult result) {
        this.lastDiceResult = result;
    }

    Setup getSetup() {
        return setup;
    }

    void setSetup(Setup setup) {
        this.setup = setup;
    }

    List<DevelopmentCard> getBoughtThisTurn() {
        return boughtThisTurn;
    }

    boolean isPlayedDevCardThisTurn() {
        return playedDevCardThisTurn;
    }

    void setPlayedDevCardThisTurn(boolean played) {
        this.playedDevCardThisTurn = played;
    }

    Player getRawLongestRoadHolder() {
        return longestRoadHolder;
    }

    void setRawLongestRoadHolder(Player player) {
        this.longestRoadHolder = player;
    }

    Player getRawLargestArmyHolder() {
        return largestArmyHolder;
    }

    void setRawLargestArmyHolder(Player player) {
        this.largestArmyHolder = player;
    }

    SpecialCard getLongestRoadCard() {
        return longestRoadCard;
    }

    SpecialCard getLargestArmyCard() {
        return largestArmyCard;
    }

    Random getRandom() {
        return random;
    }

    void setRolledThisTurn(boolean rolledThisTurn) {
        this.rolledThisTurn = rolledThisTurn;
    }

    @Override
    public boolean isSetupPhase() {
        if (setup == null) {
            return false;
        }
        try {
            setup.getCurrentPlayerID();
            return true;
        } catch (UnsupportedOperationException e) {
            return false;
        }
    }

    @Override
    public Optional<Player> getWinner() {
        return players.stream()
                .filter(player -> player.getSecretPoints() >= 10)
                .findFirst();
    }

    @Override
    public boolean hasPendingSetupRoad() {
        return isSetupPhase() && setup != null && setup.getLastBuiltPost() != null;
    }
}
