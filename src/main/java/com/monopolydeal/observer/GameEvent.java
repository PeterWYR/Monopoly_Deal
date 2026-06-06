package com.monopolydeal.observer;

/**
 * An immutable notification that something happened in the game (e.g. "GAME_STARTED",
 * "CARDS_DRAWN"). Published via {@link GameEventPublisher} so the UI and other listeners can
 * react without the game logic depending on them. {@code type} is a machine-readable tag;
 * {@code message} is a human-readable description.
 */
public record GameEvent(String type, String message) {
}
