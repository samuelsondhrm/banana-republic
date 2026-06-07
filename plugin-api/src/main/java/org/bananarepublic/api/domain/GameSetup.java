package org.bananarepublic.api.domain;

import java.util.List;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;

/**
 * GameSetup represents the Game setup interface.
 */
public interface GameSetup {
    /**
     * Setup players.
     *
     * @param board the board
     * @return the setup players value
     */
    List<Player> setupPlayers(Board board);

    /**
     * Setup board generator.
     *
     * @return the setup board generator value
     */
    BoardGenerator setupBoardGenerator();

    /**
     * Setup development cards.
     *
     * @return the setup development cards value
     */
    List<DevelopmentCard> setupDevelopmentCards();
}
