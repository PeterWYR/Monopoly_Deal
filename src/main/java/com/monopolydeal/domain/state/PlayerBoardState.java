package com.monopolydeal.domain.state;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A player's property board: the properties they have laid down, grouped by colour, plus any
 * House/Hotel improvements stacked on completed sets. This class enforces the structural rules
 * around sets and improvements (a set must be complete before it can be improved, houses come
 * before hotels, railroads/utilities can't be improved); win/rent calculations read from here.
 */
public class PlayerBoardState {
    // Properties and improvements are keyed by colour; EnumMap keeps them compact and ordered.
    private final Map<PropertyColor, List<Card>> properties = new EnumMap<>(PropertyColor.class);
    private final Map<PropertyColor, List<ActionCard>> improvements = new EnumMap<>(PropertyColor.class);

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
    public List<Card> removePropertySet(PropertyColor color) {
        if (!isCompleteSet(color)) {
            throw new IllegalArgumentException("Property set is not complete");
        }
        return List.copyOf(properties.remove(color));
    }

    public boolean containsProperty(Card card) {
        return properties.values().stream().anyMatch(cards -> cards.contains(card));
    }

    public PropertyColor getPropertyColor(Card card) {
        return properties.entrySet().stream()
                .filter(entry -> entry.getValue().contains(card))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Card is not in player's properties"));
    }

    // Adds a House/Hotel to a colour set, enforcing: improvable colour, complete set,
    // at most one house, and a hotel only on top of an existing house.
    public void addImprovement(PropertyColor color, ActionCard improvement) {
        if (!color.allowsImprovements()) {
            throw new IllegalArgumentException("Improvements cannot be added to railroads or utilities");
        }
        if (!isCompleteSet(color)) {
            throw new IllegalArgumentException("Improvements can only be added to complete property sets");
        }
        List<ActionCard> colorImprovements = improvements.computeIfAbsent(color, ignored -> new ArrayList<>());
        if (improvement.getActionType() == ActionType.HOUSE && hasImprovement(color, ActionType.HOUSE)) {
            throw new IllegalArgumentException("Property set already has a house");
        }
        if (improvement.getActionType() == ActionType.HOTEL) {
            if (!hasImprovement(color, ActionType.HOUSE)) {
                throw new IllegalArgumentException("Hotel requires a house on the property set");
            }
            if (hasImprovement(color, ActionType.HOTEL)) {
                throw new IllegalArgumentException("Property set already has a hotel");
            }
        }
        colorImprovements.add(improvement);
    }

    public PropertyColor removeImprovement(ActionCard improvement) {
        Optional<Map.Entry<PropertyColor, List<ActionCard>>> match = improvements.entrySet().stream()
                .filter(entry -> entry.getValue().contains(improvement))
                .findFirst();
        if (match.isEmpty()) {
            throw new IllegalArgumentException("Card is not in player's improvements");
        }

        Map.Entry<PropertyColor, List<ActionCard>> entry = match.get();
        entry.getValue().remove(improvement);
        if (entry.getValue().isEmpty()) {
            improvements.remove(entry.getKey());
        }
        return entry.getKey();
    }
    public List<ActionCard> removeImprovements(PropertyColor color) {
        List<ActionCard> removed = improvements.remove(color);
        return List.copyOf(removed == null ? List.of() : removed);
    }

    public boolean containsImprovement(Card card) {
        return improvements.values().stream().anyMatch(cards -> cards.contains(card));
    }

    public List<ActionCard> getImprovements(PropertyColor color) {
        return List.copyOf(improvements.getOrDefault(color, List.of()));
    }

    public Map<PropertyColor, List<ActionCard>> getAllImprovements() {
        Map<PropertyColor, List<ActionCard>> copy = new EnumMap<>(PropertyColor.class);
        improvements.forEach((color, cards) -> copy.put(color, List.copyOf(cards)));
        return copy;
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
            if (isCompleteSet(entry.getKey())) {
                count++;
            }
        }
        return count;
    }

    /** A set is complete once it holds the required number of cards for that colour. */
    public boolean isCompleteSet(PropertyColor color) {
        return properties.getOrDefault(color, List.of()).size() >= color.getSetSize();
    }

    private boolean hasImprovement(PropertyColor color, ActionType actionType) {
        return improvements.getOrDefault(color, List.of()).stream()
                .anyMatch(card -> card.getActionType() == actionType);
    }
}
