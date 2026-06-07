package org.bananarepublic.api.domain;

import org.bananarepublic.api.plugin.card.CardEffectScope;

public interface DevelopmentCard {
    String getCardName();

    String getDescription();

    void applyEffect(CardEffectScope scope, Player target);
}
