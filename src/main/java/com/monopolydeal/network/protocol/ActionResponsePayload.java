package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ActionResponsePayload(
        @JsonProperty(required = true) boolean success,
        @JsonProperty String reason) {
}
