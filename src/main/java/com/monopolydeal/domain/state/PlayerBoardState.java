package com.monopolydeal.domain.state;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PlayerBoardState {
    private final Map<PropertyColor, List<Card>> properties = new EnumMap<>(PropertyColor.class);

    public void addProperty(PropertyColor color, Card card) {
        properties.computeIfAbsent(color, ignored -> new ArrayList<>()).add(card);
    }

    public PropertyColor removeProperty(Card card) {
        Optional<Map.Entry<PropertyColor, List<Card>>> match = properties.entrySet().stream()
                .filter(entry -> entry.getValue().contains(card))
                .findFirst();
        if (match.isEmpty()) {
            throw new IllegalArgumentException("Card is not in player's properties");
        }

        Map.Entry<PropertyColor, List<Card>> entry = match.get();
        entry.getValue().remove(card);
        if (entry.getValue().isEmpty()) {
            properties.remove(entry.getKey());
        }
        return entry.getKey();
    }

    public boolean containsProperty(Card card) {
        return properties.values().stream().anyMatch(cards -> cards.contains(card));
    }

    public List<Card> getProperties(PropertyColor color) {
        return List.copyOf(properties.getOrDefault(color, List.of()));
    }

    public Map<PropertyColor, List<Card>> getAllProperties() {
        Map<PropertyColor, List<Card>> copy = new EnumMap<>(PropertyColor.class);
        properties.forEach((color, cards) -> copy.put(color, List.copyOf(cards)));
        return copy;
    }

    public int countCompleteSets() {
        int count = 0;
        for (Map.Entry<PropertyColor, List<Card>> entry : properties.entrySet()) {
            if (entry.getValue().size() >= entry.getKey().getSetSize()) {
                count++;
            }
        }
        return count;
    }
}
