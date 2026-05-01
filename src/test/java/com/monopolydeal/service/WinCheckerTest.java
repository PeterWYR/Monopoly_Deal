package com.monopolydeal.service;

import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.PropertyColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WinCheckerTest {

    @Test
    void shouldRejectPlayerWithFewerThanThreeCompleteSets() {
        Player player = new HumanPlayer("Alice");
        addCompleteBrownSet(player);
        addCompleteDarkBlueSet(player);

        assertFalse(new WinChecker().hasWon(player));
    }

    @Test
    void shouldAcceptPlayerWithThreeCompleteSets() {
        Player player = new HumanPlayer("Alice");
        addCompleteBrownSet(player);
        addCompleteDarkBlueSet(player);
        player.receivePropertyPayment(new PropertyCard("Electric Company", 2, PropertyColor.UTILITY),
                PropertyColor.UTILITY);
        player.receivePropertyPayment(new PropertyCard("Water Works", 2, PropertyColor.UTILITY),
                PropertyColor.UTILITY);

        assertTrue(new WinChecker().hasWon(player));
    }

    private void addCompleteBrownSet(Player player) {
        player.receivePropertyPayment(new PropertyCard("Mediterranean Avenue", 1, PropertyColor.BROWN),
                PropertyColor.BROWN);
        player.receivePropertyPayment(new PropertyCard("Baltic Avenue", 1, PropertyColor.BROWN),
                PropertyColor.BROWN);
    }

    private void addCompleteDarkBlueSet(Player player) {
        player.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        player.receivePropertyPayment(new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
    }
}
