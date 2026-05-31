package org.bananarepublic.core.game;

import org.bananarepublic.core.action.FollowUpAction;

import java.util.*;

public class Turn {
    private final long timeStart;
    private boolean devPlayed;
    private final int turnNum;
    private List<Collection<FollowUpAction>> followUp;
    private Map<DevelopmentCard, Integer> initialDevCardHand;

    public Turn(int turnNum, Map<DevelopmentCard, Integer> initialDevCardHand) {
        this.timeStart = System.currentTimeMillis();
        this.devPlayed = false;
        this.turnNum = turnNum;
        this.followUp = new ArrayList<>();
        this.initialDevCardHand = new HashMap<>(initialDevCardHand);
    }

    private Turn(Turn turn) {
        timeStart = turn.getTimeStart();
        devPlayed = turn.getDevPlayed();
        turnNum = turn.getTurnNum();
        followUp = turn.getFollowUp();
        initialDevCardHand = new HashMap<>(turn.getInitialDevCardHand());
    }

    public boolean waitingForFollowUp() {
        return !followUp.isEmpty();
    }

    void addFollowUp(Collection<FollowUpAction> actions) {
        List<FollowUpAction> actionsCopy = new ArrayList<>(actions);
        followUp.add(actionsCopy);
    }

    public FollowUpAction getNextFollowUp(int playerID) {
        if (!followUp.isEmpty()) {
            Collection<FollowUpAction> curr = followUp.getFirst();
            for (FollowUpAction action : curr) {
                if (action.getPlayerID() == playerID) {
                    return action;
                }
            }
        }
        return null;
    }

    public void removeFollowUp(FollowUpAction action) {
        Collection<FollowUpAction> curr = followUp.getFirst();
        curr.remove(action);
        if (curr.isEmpty()) {
            followUp.remove(curr);
        }
    }

    public void setDevPlayed(boolean devPlayed) {
        this.devPlayed = devPlayed;
    }

    public int getTurnNum() {
        return turnNum;
    }

    public List<Collection<FollowUpAction>> getFollowUp() {
        return followUp;
    }

    public long getTimeStart() {
        return timeStart;
    }

    public Map<DevelopmentCard, Integer> getInitialDevCardHand() {
        return initialDevCardHand;
    }

    public boolean hadInitialDevCard(DevelopmentCard dev) {
        return initialDevCardHand.get(dev) > 0;
    }

    public Turn getCopy() {
        return new Turn(this);
    }

    public boolean getDevPlayed() {
        return this.devPlayed;
    }
}
