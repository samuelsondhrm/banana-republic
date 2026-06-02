package org.bananarepublic.core.model;

import org.bananarepublic.api.model.CardEffectContext;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.Player;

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
    public void applyEffect(CardEffectContext ctx, Player target) {
        // Passive effect
    }
}
