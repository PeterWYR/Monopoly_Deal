package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GameOverPayload(
        @JsonProperty(required = true) String winnerName,
        @JsonProperty String reason) {

    public GameOverPayload(String winnerName) {
        this(winnerName, null);
    }
}