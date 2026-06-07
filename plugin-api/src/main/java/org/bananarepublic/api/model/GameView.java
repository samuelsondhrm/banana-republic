package org.bananarepublic.api.model;

import java.util.List;
import java.util.Optional;

import org.bananarepublic.api.board.Board;

public interface GameView {
    List<Player> getAllPlayers();

    Bank getBank();

    Board getBoard();

    Player getCurrentPlayer();

    int getCurrentPlayerIndex();

    int getTurnCounter();

    boolean isSetupPhase();

    boolean isGameOver();

    Optional<Player> getWinner();

    Optional<Player> getPlayerById(int id);

    DiceResult getDiceResult();

    boolean isTradePhase();

    Optional<Player> getLongestRoadHolder();

    Optional<Player> getLargestArmyHolder();

    List<DevelopmentCard> getDevelopmentCardDeck();
}
