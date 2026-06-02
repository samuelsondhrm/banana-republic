package org.bananarepublic.core.model;

import org.bananarepublic.api.model.CardEffectContext;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;

/**
 * Road Building card (Pembangunan Jalan).
 * Grants the player resources to build 2 roads (2 Wood and 2 Brick).
 */
public class RoadBuildingCard implements DevelopmentCard {
    public static final RoadBuildingCard INSTANCE = new RoadBuildingCard();

    private RoadBuildingCard() {
    }

    @Override
    public String getCardName() {
        return "Pembangunan Jalan";
    }

    @Override
    public String getDescription() {
        return "Memberikan sumber daya untuk membangun 2 jalan (2 Kayu dan 2 Bata).";
    }

    @Override
    public void applyEffect(CardEffectContext ctx, Player target) {
        // Add 2 WOOD and 2 BRICK from bank if available, otherwise add directly
        for (int i = 0; i < 2; i++) {
            if (ctx.getBank().hasResource(ResourceType.WOOD, 1)) {
                ctx.getBank().takeResource(ResourceType.WOOD, 1);
            }
            target.addResource(ResourceType.WOOD, 1);

            if (ctx.getBank().hasResource(ResourceType.BRICK, 1)) {
                ctx.getBank().takeResource(ResourceType.BRICK, 1);
            }
            target.addResource(ResourceType.BRICK, 1);
        }
    }
}