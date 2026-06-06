package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * The full game snapshot the server broadcasts after every change. It is tailored per recipient:
 * {@code yourHand}/{@code yourBank}/{@code yourPlayer} are this client's own cards, while
 * {@code opponents} are the redacted {@link PlayerView}s (no hands). {@link com.monopolydeal.network.client.ClientStateMapper}
 * turns this back into a domain Game for rendering.
 */
public record GameStatePayload(
        @JsonProperty(required = true) String gameState,
        @JsonProperty(required = true) String turnState,
        @JsonProperty(required = true) String currentPlayerName,
        @JsonProperty(required = true) int actionsPlayed,
        @JsonProperty(required = true) String yourPlayerName,
        @JsonProperty(required = true) List<CardView> yourHand,
        @JsonProperty(required = true) List<CardView> yourBank,
        @JsonProperty(required = true) PlayerView yourPlayer,
        @JsonProperty(required = true) List<PlayerView> opponents,
        @JsonProperty CardView discardPileTop,
        @JsonProperty(required = true) int deckSize) {
}
