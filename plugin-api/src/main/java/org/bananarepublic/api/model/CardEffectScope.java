package org.bananarepublic.api.model;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Hex;

public interface CardEffectScope {
    GameView view();

    Bank bank();

    Response<Void> movePurpleNimon(Player player, Board board, Hex target);

    Response<ResourceType> robPurpleNimon(Player robber, Player robbed);
}
