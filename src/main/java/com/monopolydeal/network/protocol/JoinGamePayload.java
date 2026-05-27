package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record JoinGamePayload(@JsonProperty(required = true) String playerName) {
}
