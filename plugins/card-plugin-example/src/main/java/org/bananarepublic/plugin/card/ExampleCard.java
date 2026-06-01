package org.bananarepublic.plugin.card;

import org.bananarepublic.api.model.CardEffectContext;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;

public class ExampleCard implements DevelopmentCard {

    @Override
    public String getCardName() {
        return "Banana Tax";
    }

    @Override
    public String getDescription() {
        return "Removes 1 BANANA from the target player if they have any.";
    }

    @Override
    public void applyEffect(CardEffectContext ctx, Player target) {
        if (target.getResourceCount(ResourceType.BANANA) > 0) {
            target.removeResource(ResourceType.BANANA, 1);
        }
    }
}
