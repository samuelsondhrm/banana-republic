package org.bananarepublic.core.service.card;

import java.util.List;

import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.support.Response;

public interface DevelopmentCardService {
    Response<DevelopmentCard> buyDevelopmentCard(Player user);

    Response<Void> useDevelopmentCard(Player user, DevelopmentCard card);

    List<DevelopmentCard> getDevelopmentCardDeck();
}
