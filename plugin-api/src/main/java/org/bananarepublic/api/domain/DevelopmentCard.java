package org.bananarepublic.api.domain;

import org.bananarepublic.api.plugin.card.CardEffectScope;

/**
 * DevelopmentCard represents the Development card interface.
 */
public interface DevelopmentCard {
    /**
     * Gets the card name.
     *
     * @return the get card name value
     */
    String getCardName();

    /**
     * Gets the description.
     *
     * @return the get description value
     */
    String getDescription();

    /**
     * Apply effect.
     *
     * @param scope the scope
     * @param target the target
     */
    void applyEffect(CardEffectScope scope, Player target);
}
