package org.bananarepublic.api.model;

import org.bananarepublic.api.game.Achievement;
import org.bananarepublic.api.game.Construction;
import org.bananarepublic.api.game.DevelopmentCardAction;
import org.bananarepublic.api.game.Production;
import org.bananarepublic.api.game.Robber;
import org.bananarepublic.api.game.Turn;

import java.util.Optional;

/**
 * Full game-state contract.
 *
 * <p>
 * Extends segregated interfaces for SOLID Interface Segregation.
 */
public interface GameState extends
        CardEffectContext,
        TradeState,
        Turn,
        Construction,
        Production,
        DevelopmentCardAction,
        Robber,
        Achievement {

    Optional<Player> getPlayerById(int id);

    DiceResult getDiceResult();

    boolean isTradePhase();
}
