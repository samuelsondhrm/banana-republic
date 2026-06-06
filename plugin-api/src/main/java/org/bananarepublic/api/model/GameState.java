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

    // TODO: interface too fat
    // jujur niatnya ini split interface, tp at the end sama aja dong, jadinya 1
    // besar jg

    // hmmm, i mean at the end perlu si, tp apakah nanti bot bakal depend ke whole
    // interface?

    // bahaya krn dia bisa akses ke semua field (e.g. roll dice berkali2, edit2
    // card, dll.)

    // Solusi: kasih read access only aja ke GameData (baca comment aku di
    // GameContext)

    // dan kasih beberapa interface yang emang dibutuhkan dia aja, misal Turn,
    // Construction, etc.

    Optional<Player> getPlayerById(int id);

    DiceResult getDiceResult();

    boolean isTradePhase();
}
