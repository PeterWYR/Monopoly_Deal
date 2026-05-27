package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record PlayerView(
        @JsonProperty(required = true) String name,
        @JsonProperty(required = true) int handSize,
        @JsonProperty(required = true) Map<String, List<CardView>> properties,
        @JsonProperty(required = true) Map<String, List<CardView>> improvements,
        @JsonProperty(required = true) List<CardView> bank,
        @JsonProperty(required = true) int completeSetCount) {
}
