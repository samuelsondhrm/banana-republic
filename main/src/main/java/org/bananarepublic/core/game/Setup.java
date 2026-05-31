package org.bananarepublic.core.game;

import org.bananarepublic.core.board.Vertex;

import java.util.Collections;
import java.util.List;

public class Setup {
    private Vertex lastBuiltPost;
    private int currentTurn;
    private final List<Integer> setupOrder;

    public Setup(List<Integer> setupOrder) {
        this.setupOrder = setupOrder;
        this.currentTurn = 0;
        this.lastBuiltPost = null;
    }

    public List<Integer> getSetupOrder() {
        return Collections.unmodifiableList(setupOrder);
    }

    public void setLastBuiltPost(Vertex v) {
        this.lastBuiltPost = v;
    }

    public void nextTurn() {
        currentTurn++;
    }

    public Vertex getLastBuiltPost() {
        return lastBuiltPost;
    }

    public int getCurrentPlayerID() {
        if (currentTurn < setupOrder.size()) {
            return setupOrder.get(currentTurn);
        }
        throw new UnsupportedOperationException("This turn is not a setup");
    }

}
