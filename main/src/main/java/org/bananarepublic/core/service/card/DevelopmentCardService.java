package org.bananarepublic.core.service.card;

import java.util.List;

import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.support.Response;

/**
 * DevelopmentCardService represents the Development card service interface.
 */
public interface DevelopmentCardService {
    /**
     * Buy development card.
     *
     * @param user the user
     * @return the buy development card value
     */
    Response<DevelopmentCard> buyDevelopmentCard(Player user);

    /**
     * Use development card.
     *
     * @param user the user
     * @param card the card
     * @return the use development card value
     */
    Response<Void> useDevelopmentCard(Player user, DevelopmentCard card);

    /**
     * Gets the development card deck.
     *
     * @return the get development card deck value
     */
    List<DevelopmentCard> getDevelopmentCardDeck();
}
