package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GameEventPayload(
        @JsonProperty(required = true) String type,
        @JsonProperty(required = true) String message) {
}