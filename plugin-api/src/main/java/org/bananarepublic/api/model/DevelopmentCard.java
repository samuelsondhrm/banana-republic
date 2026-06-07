package org.bananarepublic.api.model;

public interface DevelopmentCard {
    String getCardName();

    String getDescription();

    void applyEffect(CardEffectScope scope, Player target);
}
