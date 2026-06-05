package org.bananarepublic.api.game;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;

public interface Robber {
    Response<Void> movePurpleNimon(Player player, Board board, Hex target);

    Response<ResourceType> robPurpleNimon(Player robber, Player robbed);
}
