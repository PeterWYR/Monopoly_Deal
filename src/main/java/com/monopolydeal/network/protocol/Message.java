package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * The envelope for everything sent over the wire: a {@link MessageType} tag plus an opaque JSON
 * {@code payload}. The payload is kept as a raw {@link JsonNode} so a message can be routed by
 * its type and only deserialized to the matching payload record on demand via {@link #payloadAs}.
 */
public record Message(MessageType type, JsonNode payload) {

    /** Wraps a strongly-typed payload object into a Message, serializing it to JSON. */
    public static Message of(MessageType type, Object payload) {
        return new Message(type, MessageCodec.toJson(payload));
    }

    public <T> T payloadAs(Class<T> targetType) {
        return MessageCodec.fromJson(payload, targetType);
    }
}
