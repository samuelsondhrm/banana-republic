package org.bananarepublic.core.event;

import org.bananarepublic.core.action.Action;
import org.bananarepublic.core.action.ActionResponse;
import org.bananarepublic.core.game.Player;
import org.bananarepublic.core.game.ResourceType;
import org.bananarepublic.core.game.Mediator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Event Publisher class implementing the Publisher-Subscriber pattern.
 * Allows UI or testing views to subscribe to game state event feeds.
 */
public class GameEventPublisher {
    private static final GameEventPublisher INSTANCE = new GameEventPublisher();
    private final List<GameEventSubscriber> subscribers = new ArrayList<>();

    private GameEventPublisher() {
    }

    public static GameEventPublisher getInstance() {
        return INSTANCE;
    }

    public synchronized void subscribe(GameEventSubscriber subscriber) {
        if (subscriber != null && !subscribers.contains(subscriber)) {
            subscribers.add(subscriber);
        }
    }

    public synchronized void unsubscribe(GameEventSubscriber subscriber) {
        subscribers.remove(subscriber);
    }

    public synchronized void publishActionExecuted(Action action, Map<Integer, ActionResponse> responses) {
        List<GameEventSubscriber> targets = new ArrayList<>(subscribers);
        for (GameEventSubscriber subscriber : targets) {
            subscriber.onActionExecuted(action, responses);
        }
    }

    public synchronized void publishResourceChanged(Player player, ResourceType type, int newAmount) {
        List<GameEventSubscriber> targets = new ArrayList<>(subscribers);
        for (GameEventSubscriber subscriber : targets) {
            subscriber.onResourceChanged(player, type, newAmount);
        }
    }

    public synchronized void publishGameStatusChanged(Mediator.GameStatus newStatus) {
        List<GameEventSubscriber> targets = new ArrayList<>(subscribers);
        for (GameEventSubscriber subscriber : targets) {
            subscriber.onGameStatusChanged(newStatus);
        }
    }
}
