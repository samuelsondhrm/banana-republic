package org.bananarepublic.core.game;

import org.bananarepublic.core.board.Board;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

public interface Mediator {
    void startNextTurn();

    Player currentPlayer();

    void playDevCard();

    int addPlayer(String name);

    int addPlayer(String name, String color);

    DevelopmentCard getDevCard();

    boolean getDevCardDeckIsEmpty();

    Settings getGameSettings();

    Map<ResourceType, Double> getBankRates(int playerID);

    Board getBoard();

    Player getPlayerByID(int id);

    Collection<Player> getPlayers();

    boolean hasLongestRoad(int playerID);

    boolean hasLargestArmy(int playerID);

    GameState getGameState();

    int getNumPublicPoints(int playerID);

    int getNumTotalPoints(int playerID);

    Bank getBank();

    Player getWinner();

    boolean removePlayer(int id);

    GameStatus getGameStatus();

    Setup getSetup();

    void setGameStatus(GameStatus status);

    ArrayList<Integer> getTurnOrder();

    void addFollowUp(Collection<org.bananarepublic.core.action.FollowUpAction> actions);

    void removeFollowUp(org.bananarepublic.core.action.FollowUpAction action);

    public enum GameStatus {
        WAITING, // Waiting for players (pre-game)
        SETUP, // Placement of settlements
        PROGRESS; // Regular game in progress
    }
}
