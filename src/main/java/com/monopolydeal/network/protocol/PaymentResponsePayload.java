package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record PaymentResponsePayload(
        @JsonProperty(required = true) List<String> selectedCardIds) {
}