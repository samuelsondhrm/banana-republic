package org.bananarepublic.api.plugin.card;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.engine.GameView;
import org.bananarepublic.api.support.Response;

public interface CardEffectScope {
    GameView view();

    Bank bank();

    Response<Void> movePurpleNimon(Player player, Board board, Hex target);

    Response<ResourceType> robPurpleNimon(Player robber, Player robbed);
}
