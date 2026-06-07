package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;

/**
 * Victory Point card (Prestasi).
 * Passive card providing 1 victory point to the holder.
 */
public class VictoryPointCard implements DevelopmentCard {
    /**
     * The singleton instance.
     */
    public static final VictoryPointCard INSTANCE = new VictoryPointCard();

    /**
     * Constructs a new VictoryPointCard.
     */
    private VictoryPointCard() {
    }

    /**
     * Gets the card name.
     *
     * @return the get card name value
     */
    @Override
    public String getCardName() {
        return "Prestasi";
    }

    /**
     * Gets the description.
     *
     * @return the get description value
     */
    @Override
    public String getDescription() {
        return "Prestasi memberikan 1 VP kepada pemiliknya.";
    }

    /**
     * Apply effect.
     *
     * @param scope the scope
     * @param target the target
     */
    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        // Passive effect
    }
}
