package org.bananarepublic.core.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.plugin.bot.BotGameView;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.engine.GameEngineView;
import org.bananarepublic.api.domain.GameSetup;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.player.DefaultBank;
import org.bananarepublic.core.card.SpecialCard;
import org.bananarepublic.core.setup.Setup;

public class GameData implements GameEngineView, BotGameView {
    private final DefaultBoard board;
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
        this.board = new DefaultBoard(initializer.setupBoardGenerator());
        this.players = new ArrayList<>(initializer.setupPlayers(this.board));
        this.bank = new DefaultBank();
        this.cardDeck = new ArrayList<>(initializer.setupDevelopmentCards());
        this.random = new Random();
        initializeSetupOrder();
    }

    GameData(DefaultBoard board, List<Player> players, DefaultBank bank, List<DevelopmentCard> deck) {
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

    public DefaultBoard getConcreteBoard() {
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

    public void setCurrentPlayerIndex(int index) {
        this.currentPlayerIndex = index;
    }

    @Override
    public int getTurnCounter() {
        return turnCounter;
    }

    public void setTurnCounter(int counter) {
        this.turnCounter = counter;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public DiceResult getLastDiceResult() {
        return lastDiceResult;
    }

    public void setLastDiceResult(DiceResult result) {
        this.lastDiceResult = result;
    }

    public Setup getSetup() {
        return setup;
    }

    public void setSetup(Setup setup) {
        this.setup = setup;
    }

    public List<DevelopmentCard> getBoughtThisTurn() {
        return boughtThisTurn;
    }

    public boolean isPlayedDevCardThisTurn() {
        return playedDevCardThisTurn;
    }

    public void setPlayedDevCardThisTurn(boolean played) {
        this.playedDevCardThisTurn = played;
    }

    public Player getRawLongestRoadHolder() {
        return longestRoadHolder;
    }

    public void setRawLongestRoadHolder(Player player) {
        this.longestRoadHolder = player;
    }

    public Player getRawLargestArmyHolder() {
        return largestArmyHolder;
    }

    public void setRawLargestArmyHolder(Player player) {
        this.largestArmyHolder = player;
    }

    public SpecialCard getLongestRoadCard() {
        return longestRoadCard;
    }

    public SpecialCard getLargestArmyCard() {
        return largestArmyCard;
    }

    public Random getRandom() {
        return random;
    }

    public void setRolledThisTurn(boolean rolledThisTurn) {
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
