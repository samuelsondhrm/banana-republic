package org.bananarepublic.core.game;

import org.bananarepublic.api.model.Bank;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.DiceResult;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.model.SpecialCard;

import java.util.List;
import java.util.Random;

public interface GameContextState {
    ConcreteBoard getConcreteBoard();

    List<Player> getPlayers();

    Bank getBank();

    List<DevelopmentCard> getCardDeck();

    int getCurrentPlayerIndex();

    void setCurrentPlayerIndex(int index);

    int getTurnCounter();

    void setTurnCounter(int counter);

    boolean isGameOver();

    void setGameOver(boolean gameOver);

    DiceResult getLastDiceResult();

    void setLastDiceResult(DiceResult result);

    Setup getSetup();

    void setSetup(Setup setup);

    List<DevelopmentCard> getBoughtThisTurn();

    boolean isPlayedDevCardThisTurn();

    void setPlayedDevCardThisTurn(boolean played);

    Player getRawLongestRoadHolder();

    void setRawLongestRoadHolder(Player player);

    Player getRawLargestArmyHolder();

    void setRawLargestArmyHolder(Player player);

    SpecialCard getLongestRoadCard();

    SpecialCard getLargestArmyCard();

    Random getRandom();
}
