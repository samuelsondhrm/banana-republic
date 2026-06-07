package org.bananarepublic.core.service.robber;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;

public interface RobberService {
    Response<Void> movePurpleNimon(Player player, Board board, Hex target);

    Response<ResourceType> robPurpleNimon(Player robber, Player robbed);
}
