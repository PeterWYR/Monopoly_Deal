package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ActionRequestPayload(
        @JsonProperty(required = true) String actionType,
        @JsonProperty String cardId,
        @JsonProperty String targetPlayerName,
        @JsonProperty String propertyColor,
        @JsonProperty String destinationColor,
        @JsonProperty String targetPropertyCardId,
        @JsonProperty String currentPlayerPropertyCardId,
        @JsonProperty String targetDestinationColor,
        @JsonProperty String currentPlayerDestinationColor,
        @JsonProperty java.util.List<String> paymentCardIds,
        @JsonProperty java.util.Map<String, java.util.List<String>> paymentsByPlayer,
        @JsonProperty String rentCardId,
        @JsonProperty String doubleRentCardId,
        @JsonProperty String justSayNoCardId) {
}
