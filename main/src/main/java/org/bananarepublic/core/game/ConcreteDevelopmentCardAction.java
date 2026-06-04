package org.bananarepublic.core.game;

import org.bananarepublic.api.model.CardEffectContext;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.game.DevelopmentCardAction;
import org.bananarepublic.core.model.VictoryPointCard;

import java.util.List;

public class ConcreteDevelopmentCardAction implements DevelopmentCardAction {
    private final GameContextState state;
    private final CardEffectContext cardEffectContext;

    public ConcreteDevelopmentCardAction(GameContextState state, CardEffectContext cardEffectContext) {
        this.state = state;
        this.cardEffectContext = cardEffectContext;
    }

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
        card.applyEffect(cardEffectContext, user);

        return Response.ok("Development card used successfully");
    }

    @Override
    public List<DevelopmentCard> getDevelopmentCardDeck() {
        return state.getCardDeck();
    }
}
