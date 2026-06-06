package com.monopolydeal.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * The "subject" in the Observer pattern. Game logic publishes {@link GameEvent}s here, and
 * registered {@link GameEventListener}s (typically the UI) are notified. This decouples the
 * core rules from how events are displayed — the domain never needs to know about the UI.
 */
public class GameEventPublisher {
    private final List<GameEventListener> listeners = new ArrayList<>();

    public void subscribe(GameEventListener listener) {
        listeners.add(listener);
    }

    public void publish(GameEvent event) {
        // Iterate over a copy so a listener may subscribe/unsubscribe during notification.
        for (GameEventListener listener : List.copyOf(listeners)) {
            listener.onEvent(event);
        }
    }
}
