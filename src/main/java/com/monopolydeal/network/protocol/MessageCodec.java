package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Central JSON (de)serialization for the protocol, wrapping a single shared Jackson
 * {@link ObjectMapper}. Converts {@link Message}s and payloads to/from the JSON text that is
 * actually sent over the WebSocket; all encoding failures are surfaced as IllegalArgumentException.
 */
public final class MessageCodec {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private MessageCodec() {
    }

    public static JsonNode toJson(Object value) {
        return MAPPER.valueToTree(value);
    }

    public static <T> T fromJson(JsonNode node, Class<T> targetType) {
        try {
            return MAPPER.treeToValue(node, targetType);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to deserialize " + targetType.getSimpleName(), e);
        }
    }

    public static Message decode(String text) {
        try {
            return MAPPER.readValue(text, Message.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to decode message: " + text, e);
        }
    }

    public static String encode(Message message) {
        try {
            return MAPPER.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to encode message", e);
        }
    }
}
