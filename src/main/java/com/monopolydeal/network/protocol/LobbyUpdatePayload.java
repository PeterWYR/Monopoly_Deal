package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record LobbyUpdatePayload(
        @JsonProperty(required = true) List<String> players,
        @JsonProperty(required = true) Map<String, Boolean> readyStatus,
        @JsonProperty String hostName) {
}
