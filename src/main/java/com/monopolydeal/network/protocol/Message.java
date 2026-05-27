package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.databind.JsonNode;

public record Message(MessageType type, JsonNode payload) {

    public static Message of(MessageType type, Object payload) {
        return new Message(type, MessageCodec.toJson(payload));
    }

    public <T> T payloadAs(Class<T> targetType) {
        return MessageCodec.fromJson(payload, targetType);
    }
}
