package org.bananarepublic.api.model;

import java.util.List;

public interface GameState {
    List<Player> getAllPlayers();
    Bank getBank();
}
