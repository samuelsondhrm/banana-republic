package org.bananarepublic.api.game;

import java.util.Optional;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.Response;

public interface Turn {
    Player getCurrentPlayer();

    int getCurrentPlayerIndex();

    int getTurnCounter();

    boolean isSetupPhase();

    boolean isGameOver();

    Optional<Player> getWinner();

    Response<Void> endTurn();

    Response<Player> checkStatus();
}
