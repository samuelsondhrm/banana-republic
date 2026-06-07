package org.bananarepublic.plugin.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;

/**
 * ExampleCard represents the Example card class.
 */
public class ExampleCard implements DevelopmentCard {

    /**
     * Constructs a new ExampleCard.
     */
    public ExampleCard() {
    }

    /**
     * Gets the card name.
     *
     * @return the get card name value
     */
    @Override
    public String getCardName() {
        return "Banana Tax";
    }

    /**
     * Gets the description.
     *
     * @return the get description value
     */
    @Override
    public String getDescription() {
        return "Removes 1 BANANA from the target player if they have any.";
    }

    /**
     * Apply effect.
     *
     * @param scope  the scope
     * @param target the target
     */
    @Override
    public void applyEffect(CardEffectScope scope, Player target) {
        if (target.getResourceCount(ResourceType.BANANA) > 0) {
            target.removeResource(ResourceType.BANANA, 1);
        }
    }
}
