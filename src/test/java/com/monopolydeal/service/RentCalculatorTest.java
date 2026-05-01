package com.monopolydeal.service;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RentCalculatorTest {

    @Test
    void shouldCalculateRentFromPropertyCountInColorSet() {
        Player player = new HumanPlayer("Alice");
        player.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        assertEquals(3, new RentCalculator().calculateRent(player, PropertyColor.DARK_BLUE));

        player.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        assertEquals(8, new RentCalculator().calculateRent(player, PropertyColor.DARK_BLUE));
    }

    @Test
    void shouldUseColorSpecificRentValues() {
        Player player = new HumanPlayer("Alice");
        player.receivePropertyPayment(new PropertyCard("St. James Place", 2, PropertyColor.ORANGE),
                PropertyColor.ORANGE);
        player.receivePropertyPayment(new PropertyCard("Tennessee Avenue", 2, PropertyColor.ORANGE),
                PropertyColor.ORANGE);

        assertEquals(3, new RentCalculator().calculateRent(player, PropertyColor.ORANGE));
    }

    @Test
    void shouldAddHouseAndHotelBonusToRent() {
        Player player = new HumanPlayer("Alice");
        player.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        player.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        player.getBoardState().addImprovement(PropertyColor.DARK_BLUE,
                new ActionCard("House", 3, ActionType.HOUSE));
        player.getBoardState().addImprovement(PropertyColor.DARK_BLUE,
                new ActionCard("Hotel", 4, ActionType.HOTEL));

        assertEquals(15, new RentCalculator().calculateRent(player, PropertyColor.DARK_BLUE));
    }

    @Test
    void shouldRejectRentWhenPlayerHasNoPropertiesInColor() {
        Player player = new HumanPlayer("Alice");

        assertThrows(IllegalArgumentException.class,
                () -> new RentCalculator().calculateRent(player, PropertyColor.GREEN));
    }
}
