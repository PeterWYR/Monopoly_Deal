package com.monopolydeal.domain.state;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class PlayerBoardState {
    private final Map<PropertyColor, List<Card>> properties = new EnumMap<>(PropertyColor.class);

    public void addProperty(PropertyColor color, Card card) {
        properties.computeIfAbsent(color, ignored -> new ArrayList<>()).add(card);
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
