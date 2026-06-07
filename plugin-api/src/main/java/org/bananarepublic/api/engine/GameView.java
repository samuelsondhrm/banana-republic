package org.bananarepublic.api.engine;

import java.util.List;
import java.util.Optional;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.domain.Player;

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
