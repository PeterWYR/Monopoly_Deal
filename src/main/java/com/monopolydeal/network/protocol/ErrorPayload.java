package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ErrorPayload(
        @JsonProperty(required = true) String message) {
}
