package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * The wire representation of a single card: a flat, JSON-friendly DTO carrying every field any card
 * type might need ({@code propertyColor}, {@code actionType}, {@code supportedColors} are filled in
 * only when relevant). {@code ClientCards} reconstructs the matching domain card from this.
 */
public record CardView(
        @JsonProperty(required = true) String cardId,
        @JsonProperty(required = true) String name,
        @JsonProperty(required = true) String type,
        @JsonProperty(required = true) int monetaryValue,
        @JsonProperty String propertyColor,
        @JsonProperty String actionType,
        @JsonProperty List<String> supportedColors) {
}
