package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;

/**
 * Road Building card (Pembangunan Jalan).
 * Allows the player to place 2 roads for free.
 */
public class RoadBuildingCard implements DevelopmentCard {
    /**
     * The singleton instance.
     */
    public static final RoadBuildingCard INSTANCE = new RoadBuildingCard();

    /**
     * Constructs a new RoadBuildingCard.
     */
    private RoadBuildingCard() {
    }

    /**
     * Gets the card name.
     *
     * @return the get card name value
     */
    @Override
    public String getCardName() {
        return "Pembangunan Jalan";
    }

    /**
     * Gets the description.
     *
     * @return the get description value
     */
    @Override
    public String getDescription() {
        return "Bangun 2 jalan gratis tanpa biaya sumber daya.";
    }

    /**
     * Apply effect.
     * No-op: the UI handles the 2 free road placements directly via buildRoad(..., charge=false).
     *
     * @param scope  the scope
     * @param target the target
     */
    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        // No-op: free road placement is handled by the UI interaction flow
    }
}
