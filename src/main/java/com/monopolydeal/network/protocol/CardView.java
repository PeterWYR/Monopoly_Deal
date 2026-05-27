package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record CardView(
        @JsonProperty(required = true) String cardId,
        @JsonProperty(required = true) String name,
        @JsonProperty(required = true) String type,
        @JsonProperty(required = true) int monetaryValue,
        @JsonProperty String propertyColor,
        @JsonProperty String actionType,
        @JsonProperty List<String> supportedColors) {
}
