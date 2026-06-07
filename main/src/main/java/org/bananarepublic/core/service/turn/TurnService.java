package org.bananarepublic.core.service.turn;

import java.util.Optional;

import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.support.Response;

public interface TurnService {
    Player getCurrentPlayer();

    int getCurrentPlayerIndex();

    int getTurnCounter();

    boolean isSetupPhase();

    boolean isGameOver();

    Optional<Player> getWinner();

    Response<Void> endTurn();

    Response<Player> checkStatus();
}
