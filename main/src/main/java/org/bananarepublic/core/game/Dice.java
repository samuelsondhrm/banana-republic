package org.bananarepublic.core.game;

import java.util.Random;
public class Dice {
    private int d1;
    private int d2;

    public Dice(){
        this.d1 = 0;
        this.d2 = 0;
    }
    public int roll(){
        Random rand = new Random();
        int num1 = rand.nextInt(6) + 1;
        int num2 = rand.nextInt(6) + 1;
        this.d1 = num1;
        this.d2 = num2;
        return d1 + d2;
    }

    public int rollDiceManual(int d1, int d2){
        this.d1 = d1;
        this.d2 = d2;
        return d1 + d2;
    }

    // getter for UI
    public int getD1() {
        return d1;
    }

    // getter for UI
    public int getD2() {
        return d2;
    }
}
