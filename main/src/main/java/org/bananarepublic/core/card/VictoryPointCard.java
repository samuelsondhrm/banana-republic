package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;

/**
 * Victory Point card (Prestasi).
 * Passive card providing 1 victory point to the holder.
 */
public class VictoryPointCard implements DevelopmentCard {
    public static final VictoryPointCard INSTANCE = new VictoryPointCard();

    private VictoryPointCard() {
    }

    @Override
    public String getCardName() {
        return "Prestasi";
    }

    @Override
    public String getDescription() {
        return "Prestasi memberikan 1 VP kepada pemiliknya.";
    }

    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        // Passive effect
    }
}
