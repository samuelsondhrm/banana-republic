package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;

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
    public void applyEffect(CardEffectScope scope, Player target) {
        target.addArmyCount();
    }
}
