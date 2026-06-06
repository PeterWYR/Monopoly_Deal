package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * A redacted, network-safe snapshot of one player as seen by others. It deliberately exposes only
 * public information — the opponent's hand is reduced to {@code handSize} (a count, not the cards),
 * while bank, properties and improvements are visible. This is how the server hides hidden
 * information when broadcasting game state; the owning player's own hand is sent separately.
 */
public record PlayerView(
        @JsonProperty(required = true) String name,
        @JsonProperty(required = true) int handSize,
        @JsonProperty(required = true) Map<String, List<CardView>> properties,
        @JsonProperty(required = true) Map<String, List<CardView>> improvements,
        @JsonProperty(required = true) List<CardView> bank,
        @JsonProperty(required = true) int completeSetCount) {
}
