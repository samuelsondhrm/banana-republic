package org.bananarepublic.core.model;

import org.bananarepublic.api.model.CardEffectContext;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.Player;

/**
 * Knight card (Penjaga).
 * Increments the player's Knight count (army count) when played.
 */
public class KnightCard implements DevelopmentCard {
    public static final KnightCard INSTANCE = new KnightCard();

    private KnightCard() {
    }

    @Override
    public String getCardName() {
        return "Penjaga";
    }

    @Override
    public String getDescription() {
        return "Memindahkan Nimon Ungu dan mencuri kartu lawan.";
    }

    @Override
    public void applyEffect(CardEffectContext ctx, Player target) {
        target.addArmyCount();
    }
}
