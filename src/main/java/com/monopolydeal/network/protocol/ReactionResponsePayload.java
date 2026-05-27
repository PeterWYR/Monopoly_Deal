package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ReactionResponsePayload(
        @JsonProperty(required = true) boolean useJustSayNo,
        @JsonProperty String justSayNoCardId) {
}
