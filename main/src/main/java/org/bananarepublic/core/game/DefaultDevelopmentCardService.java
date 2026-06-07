package org.bananarepublic.core.game;

import org.bananarepublic.api.model.CardEffectScope;

public class DefaultDevelopmentCardService extends ConcreteDevelopmentCardAction {
    public DefaultDevelopmentCardService(GameData data, CardEffectScope scope) {
        super(data, scope);
    }
}
