package org.bananarepublic.core.service.production;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.support.Response;

/**
 * ProductionService represents the Production service interface.
 */
public interface ProductionService {
    /**
     * Roll dice.
     *
     * @return the roll dice value
     */
    Response<DiceResult> rollDice();

    /**
     * Roll dice.
     *
     * @param d1 the d1
     * @param d2 the d2
     * @return the roll dice value
     */
    Response<DiceResult> rollDice(int d1, int d2);

    /**
     * Gather resource.
     *
     * @param diceNumber the dice number
     * @param board the board
     * @return the gather resource value
     */
    Response<Void> gatherResource(int diceNumber, Board board);
}
