package org.bananarepublic.api.model;

public interface DevelopmentCard {
    String getCardName();

    String getDescription();

    void applyEffect(CardEffectContext ctx, Player target);
}
