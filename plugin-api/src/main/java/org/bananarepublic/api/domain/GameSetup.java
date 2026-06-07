package org.bananarepublic.api.domain;

import java.util.List;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;

public interface GameSetup {
    List<Player> setupPlayers(Board board);

    BoardGenerator setupBoardGenerator();

    List<DevelopmentCard> setupDevelopmentCards();
}
