package org.bananarepublic.core.service.robber;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;

/**
 * RobberService represents the Robber service interface.
 */
public interface RobberService {
    /**
     * Move purple nimon.
     *
     * @param player the player
     * @param board the board
     * @param target the target
     * @return the move purple nimon value
     */
    Response<Void> movePurpleNimon(Player player, Board board, Hex target);

    /**
     * Rob purple nimon.
     *
     * @param robber the robber
     * @param robbed the robbed
     * @return the rob purple nimon value
     */
    Response<ResourceType> robPurpleNimon(Player robber, Player robbed);
}
