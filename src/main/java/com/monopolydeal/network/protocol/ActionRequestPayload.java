package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A client→server request to make a move. {@code actionType} (e.g. "RENT", "SLY_DEAL") selects the
 * move; the remaining fields are the optional arguments that move needs, and any not relevant to
 * the chosen action are simply left null. One flexible payload thus covers every kind of move.
 */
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
