package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentRequestPayload(
        @JsonProperty(required = true) String fromPlayerName,
        @JsonProperty(required = true) String actionType,
        @JsonProperty(required = true) int amountDue,
        @JsonProperty(required = true) int timeoutSeconds,
        @JsonProperty(required = true) String description) {
}