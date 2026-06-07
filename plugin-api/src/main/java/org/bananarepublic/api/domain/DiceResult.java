package org.bananarepublic.api.domain;

/**
 * DiceResult represents the Dice result record.
 *
 * @param d1 the first die value
 * @param d2 the second die value
 */
public record DiceResult(int d1, int d2) {
    /**
     * Total.
     *
     * @return the total value
     */
    public int total() {
        return d1 + d2;
    }
}
