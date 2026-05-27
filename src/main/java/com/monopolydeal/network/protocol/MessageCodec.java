package com.monopolydeal.network.protocol;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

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
