package org.bananarepublic.api;

import org.bananarepublic.api.model.GameState;
import org.bananarepublic.api.model.Player;

public interface ExperimentCard {
    String getCardName();
    String getDescription();
    void applyEffect(GameState state, Player target);
}
