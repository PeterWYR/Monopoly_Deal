package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReactionRequestPayload(
        @JsonProperty(required = true) String actorName,
        @JsonProperty(required = true) String actionType,
        @JsonProperty(required = true) int timeoutSeconds,
        @JsonProperty String description) {
}
