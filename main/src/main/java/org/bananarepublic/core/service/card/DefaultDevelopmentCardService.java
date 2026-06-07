package org.bananarepublic.core.service.card;

import org.bananarepublic.api.plugin.card.CardEffectScope;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.core.card.VictoryPointCard;
import org.bananarepublic.core.engine.GameData;

import java.util.List;

/**
 * DefaultDevelopmentCardService represents the Default development card service class.
 */
public class DefaultDevelopmentCardService implements DevelopmentCardService {
    /**
     * The state.
     */
    private final GameData state;
    /**
     * The card effect scope.
     */
    private final CardEffectScope cardEffectScope;

    /**
     * Constructs a new DefaultDevelopmentCardService.
     *
     * @param state the state
     * @param cardEffectScope the card effect scope
     */
    public DefaultDevelopmentCardService(GameData state, CardEffectScope cardEffectScope) {
        this.state = state;
        this.cardEffectScope = cardEffectScope;
    }

    /**
     * Buy development card.
     *
     * @param user the user
     * @return the buy development card value
     */
    @Override
    public Response<DevelopmentCard> buyDevelopmentCard(Player user) {
        if (!user.canBuyDevelopmentCard()) {
            return Response.err("Not enough resources to buy a development card");
        }
        if (state.getCardDeck().isEmpty()) {
            return Response.err("No development cards available");
        }

        user.removeResource(ResourceType.ORE, 1);
        user.removeResource(ResourceType.GRAIN, 1);
        user.removeResource(ResourceType.BANANA, 1);
        state.getBank().returnResource(ResourceType.ORE, 1);
        state.getBank().returnResource(ResourceType.GRAIN, 1);
        state.getBank().returnResource(ResourceType.BANANA, 1);

        DevelopmentCard card = state.getCardDeck().remove(state.getCardDeck().size() - 1);
        user.addCard(card);
        state.getBoughtThisTurn().add(card);

        return Response.ok(card, "Development card bought successfully");
    }

    /**
     * Use development card.
     *
     * @param user the user
     * @param card the card
     * @return the use development card value
     */
    @Override
    public Response<Void> useDevelopmentCard(Player user, DevelopmentCard card) {
        Player currentPlayer = state.getPlayers().get(state.getCurrentPlayerIndex());
        if (!user.equals(currentPlayer)) {
            return Response.err("You can only play development cards on your own turn");
        }
        if (!user.getCards().contains(card)) {
            return Response.err("You do not have that development card");
        }
        if (state.isPlayedDevCardThisTurn()) {
            return Response.err("You can only play at most one development card per turn");
        }
        if (state.getBoughtThisTurn().contains(card) && !(card instanceof VictoryPointCard)) {
            return Response.err("You cannot play a development card on the turn you bought it");
        }

        state.setPlayedDevCardThisTurn(true);
        user.removeCard(card);
        card.applyEffect(cardEffectScope, user);

        return Response.ok("Development card used successfully");
    }

    /**
     * Gets the development card deck.
     *
     * @return the get development card deck value
     */
    @Override
    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return state.getCardDeck();
    }
}
