package org.bananarepublic.api.game;

import java.util.List;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.Response;

public interface DevelopmentCardAction {
    Response<DevelopmentCard> buyDevelopmentCard(Player user);

    Response<Void> useDevelopmentCard(Player user, DevelopmentCard card);

    List<DevelopmentCard> getDevelopmentCardDeck();
}
