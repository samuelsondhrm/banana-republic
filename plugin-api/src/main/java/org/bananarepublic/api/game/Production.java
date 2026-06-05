package org.bananarepublic.api.game;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.model.DiceResult;
import org.bananarepublic.api.model.Response;

public interface Production {
    Response<DiceResult> rollDice();

    Response<DiceResult> rollDice(int d1, int d2);

    Response<Void> gatherResource(int diceNumber, Board board);
}
