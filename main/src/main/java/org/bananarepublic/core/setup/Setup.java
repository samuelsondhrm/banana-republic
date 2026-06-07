package org.bananarepublic.core.setup;

import java.util.Collections;
import java.util.List;

import org.bananarepublic.api.board.Vertex;

/**
 * Setup represents the Setup class.
 */
public class Setup {
    /**
     * The last built post.
     */
    private Vertex lastBuiltPost;
    /**
     * The current turn.
     */
    private int currentTurn;
    /**
     * The setup order.
     */
    private final List<Integer> setupOrder;

    /**
     * Constructs a new Setup.
     *
     * @param setupOrder the setup order
     */
    public Setup(List<Integer> setupOrder) {
        this.setupOrder = setupOrder;
        this.currentTurn = 0;
        this.lastBuiltPost = null;
    }

    /**
     * Gets the setup order.
     *
     * @return the get setup order value
     */
    public List<Integer> getSetupOrder() {
        return Collections.unmodifiableList(setupOrder);
    }

    /**
     * Returns whether the current setup turn is in the reverse second round.
     *
     * @return {@code true} during the second setup placement round
     */
    public boolean isSecondRound() {
        return currentTurn >= setupOrder.size() / 2 && currentTurn < setupOrder.size();
    }

    /**
     * Sets the last built post.
     *
     * @param v the v
     */
    public void setLastBuiltPost(Vertex v) {
        this.lastBuiltPost = v;
    }

    /**
     * Next turn.
     */
    public void nextTurn() {
        currentTurn++;
    }

    /**
     * Gets the last built post.
     *
     * @return the get last built post value
     */
    public Vertex getLastBuiltPost() {
        return lastBuiltPost;
    }

    /**
     * Gets the current player id.
     *
     * @return the get current player id value
     */
    public int getCurrentPlayerID() {
        if (currentTurn < setupOrder.size()) {
            return setupOrder.get(currentTurn);
        }
        throw new UnsupportedOperationException("This turn is not a setup");
    }

}
