package org.bananarepublic.api.model;

import java.util.List;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Hex;

/**
 * Minimal view of game state exposed to DevelopmentCard effects.
 * Cards may query players, bank, and board, and trigger robber mechanics —
 * but cannot directly invoke build actions or advance the turn.
 */
public interface CardEffectContext {
    List<Player> getAllPlayers();

    Bank getBank();

    Board getBoard();

    Response<Void> movePurpleNimon(Player player, Board board, Hex target);

    Response<ResourceType> robPurpleNimon(Player robber, Player robbed);
}
