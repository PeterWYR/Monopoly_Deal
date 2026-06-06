package com.monopolydeal.service;

import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Computes how much rent a colour set charges. Rent scales with how many properties of that
 * colour the owner holds (the per-colour {@code RENT_BY_COLOR} table) and is increased by any
 * House (+3) or Hotel (+4) built on the set.
 */
public class RentCalculator {

    private static final int HOUSE_RENT_BONUS = 3;
    private static final int HOTEL_RENT_BONUS = 4;

    // Rent ladder per colour: index i = rent for owning (i+1) properties of that colour.
    private static final Map<PropertyColor, List<Integer>> RENT_BY_COLOR = createRentTable();

    public int calculateRent(Player owner, PropertyColor color) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(color, "color");

        int propertyCount = owner.getBoardState().getProperties(color).size();
        if (propertyCount == 0) {
            throw new IllegalArgumentException("Player has no properties in " + color);
        }

        // Cap the index at the table size: extra duplicate properties beyond a full set
        // don't raise rent further.
        List<Integer> rentValues = RENT_BY_COLOR.get(color);
        int rentIndex = Math.min(propertyCount, rentValues.size()) - 1;

        int baseRent = rentValues.get(rentIndex);
        int improvementBonus = calculateImprovementBonus(owner, color);

        return baseRent + improvementBonus;
    }

    private int calculateImprovementBonus(Player owner, PropertyColor color) {
        return owner.getBoardState().getImprovements(color).stream()
                .mapToInt(card -> {
                    ActionType actionType = card.getActionType();
                    if (actionType == ActionType.HOUSE) {
                        return HOUSE_RENT_BONUS;
                    }
                    if (actionType == ActionType.HOTEL) {
                        return HOTEL_RENT_BONUS;
                    }
                    return 0;
                })
                .sum();
    }

    private static Map<PropertyColor, List<Integer>> createRentTable() {
        Map<PropertyColor, List<Integer>> rentTable = new EnumMap<>(PropertyColor.class);

        rentTable.put(PropertyColor.BROWN, List.of(1, 2));
        rentTable.put(PropertyColor.LIGHT_BLUE, List.of(1, 2, 3));
        rentTable.put(PropertyColor.PINK, List.of(1, 2, 4));
        rentTable.put(PropertyColor.ORANGE, List.of(1, 3, 5));
        rentTable.put(PropertyColor.RED, List.of(2, 3, 6));
        rentTable.put(PropertyColor.YELLOW, List.of(2, 4, 6));
        rentTable.put(PropertyColor.GREEN, List.of(2, 4, 7));
        rentTable.put(PropertyColor.DARK_BLUE, List.of(3, 8));
        rentTable.put(PropertyColor.RAILROAD, List.of(1, 2, 3, 4));
        rentTable.put(PropertyColor.UTILITY, List.of(1, 2));

        return Map.copyOf(rentTable);
    }
}