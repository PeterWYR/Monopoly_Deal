package com.monopolydeal.observer;

/** Observer interface: implemented by anything that wants to be notified of {@link GameEvent}s. */
public interface GameEventListener {
    void onEvent(GameEvent event);
}
