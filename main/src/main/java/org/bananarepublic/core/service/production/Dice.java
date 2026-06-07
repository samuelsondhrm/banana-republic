package org.bananarepublic.core.service.production;

import java.util.Random;

/**
 * Dice represents a pair of six-sided dice used in the game
 */
public class Dice {
    /**
     * Value of the first die
     */
    private int d1;

    /**
     * Value of the second die
     */
    private int d2;

    /**
     * Constructor for Dice, initializes both dice to 0
     */
    public Dice() {
        this.d1 = 0;
        this.d2 = 0;
    }

    /**
     * Rolls both dice randomly and returns the sum
     * 
     * @return sum of two dice (2-12)
     */
    public int roll() {
        Random rand = new Random();
        int num1 = rand.nextInt(6) + 1;
        int num2 = rand.nextInt(6) + 1;
        this.d1 = num1;
        this.d2 = num2;
        return d1 + d2;
    }

    /**
     * Manually sets both dice values and returns the sum
     * 
     * @param d1 value of first die
     * @param d2 value of second die
     * @return sum of both dice
     */
    public int rollDiceManual(int d1, int d2) {
        this.d1 = d1;
        this.d2 = d2;
        return d1 + d2;
    }

    /**
     * Getter for the first die value
     * 
     * @return value of first die
     */
    public int getD1() {
        return d1;
    }

    /**
     * Getter for the second die value
     * 
     * @return value of second die
     */
    public int getD2() {
        return d2;
    }
}