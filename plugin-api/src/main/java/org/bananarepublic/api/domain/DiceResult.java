package org.bananarepublic.api.domain;

public record DiceResult(int d1, int d2) {
    public int total() {
        return d1 + d2;
    }
}
