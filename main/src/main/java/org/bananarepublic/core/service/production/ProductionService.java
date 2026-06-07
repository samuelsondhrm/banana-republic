package org.bananarepublic.core.service.production;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.support.Response;

public interface ProductionService {
    Response<DiceResult> rollDice();

    Response<DiceResult> rollDice(int d1, int d2);

    Response<Void> gatherResource(int diceNumber, Board board);
}
