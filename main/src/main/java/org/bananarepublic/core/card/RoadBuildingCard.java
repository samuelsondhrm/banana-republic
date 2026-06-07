package org.bananarepublic.core.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;

/**
 * Road Building card (Pembangunan Jalan).
 * Grants the player resources to build 2 roads (2 Wood and 2 Brick).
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
        return "Memberikan sumber daya untuk membangun 2 jalan (2 Kayu dan 2 Bata).";
    }

    /**
     * Apply effect.
     *
     * @param scope the scope
     * @param target the target
     */
    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        // Add 2 WOOD and 2 BRICK from bank if available, otherwise add directly
        for (int i = 0; i < 2; i++) {
            if (scope.bank().hasResource(ResourceType.WOOD, 1)) {
                scope.bank().takeResource(ResourceType.WOOD, 1);
            }
            target.addResource(ResourceType.WOOD, 1);

            if (scope.bank().hasResource(ResourceType.BRICK, 1)) {
                scope.bank().takeResource(ResourceType.BRICK, 1);
            }
            target.addResource(ResourceType.BRICK, 1);
        }
    }
}
