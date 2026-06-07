package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;

/**
 * Knight card (Penjaga).
 * Increments the player's Knight count (army count) when played.
 */
public class KnightCard implements DevelopmentCard {
    /**
     * The singleton instance.
     */
    public static final KnightCard INSTANCE = new KnightCard();

    /**
     * Constructs a new KnightCard.
     */
    private KnightCard() {
    }

    /**
     * Gets the card name.
     *
     * @return the get card name value
     */
    @Override
    public String getCardName() {
        return "Penjaga";
    }

    /**
     * Gets the description.
     *
     * @return the get description value
     */
    @Override
    public String getDescription() {
        return "Memindahkan Nimon Ungu dan mencuri kartu lawan.";
    }

    /**
     * Apply effect.
     *
     * @param scope the scope
     * @param target the target
     */
    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        target.addArmyCount();
    }
}
