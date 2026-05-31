package org.bananarepublic.core.event;

import org.bananarepublic.core.action.Action;
import org.bananarepublic.core.action.ActionResponse;
import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;
import org.bananarepublic.core.game.Mediator;

import java.util.Map;

/**
 * Event Subscriber interface to be implemented by UI/Test layers
 * to receive core event updates from the game publisher.
 */
public interface GameEventSubscriber {
    /**
     * Triggered after any action gets executed.
     */
    void onActionExecuted(Action action, Map<Integer, ActionResponse> responses);

    /**
     * Triggered when a player's resource amount is updated.
     */
    void onResourceChanged(Player player, ResourceType type, int newAmount);

    /**
     * Triggered when the overall game phase/status changes.
     */
    void onGameStatusChanged(Mediator.GameStatus newStatus);
}
