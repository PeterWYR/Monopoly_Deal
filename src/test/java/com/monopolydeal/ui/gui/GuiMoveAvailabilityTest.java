package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.RentCard;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.service.DeckFactory;
import com.monopolydeal.service.TurnManager;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GuiMoveAvailabilityTest {

    @Test
    void shouldOnlyOfferOwnedColorsSupportedBySelectedRentCard() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        RentCard rentCard = new RentCard("Red / Yellow Rent", 1,
                Set.of(PropertyColor.RED, PropertyColor.YELLOW));
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);
        currentPlayer.receivePropertyPayment(new PropertyCard("Fleet Street", 3, PropertyColor.RED),
                PropertyColor.RED);

        assertEquals(List.of(PropertyColor.RED),
                GuiMoveAvailability.chargeableRentColors(currentPlayer, rentCard));
    }

    @Test
    void shouldNotOfferTwoColorRentCardWhenPlayerOwnsNeitherSupportedColor() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        RentCard invalidRentCard = new RentCard("Red / Yellow Rent", 1,
                Set.of(PropertyColor.RED, PropertyColor.YELLOW));
        RentCard validRentCard = new RentCard("Dark Blue / Green Rent", 1,
                Set.of(PropertyColor.DARK_BLUE, PropertyColor.GREEN));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        currentPlayer.draw(invalidRentCard);
        currentPlayer.draw(validRentCard);
        currentPlayer.draw(doubleRent);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        assertEquals(List.of(validRentCard), GuiMoveAvailability.chargeableRentCards(game, doubleRent));
    }

    @Test
    void shouldDisableDoubleRentWhenOnlyRentCardHasNoMatchingOwnedColor() {
        Game game = actionGame();
        Player currentPlayer = game.getCurrentPlayer();
        RentCard invalidRentCard = new RentCard("Red / Yellow Rent", 1,
                Set.of(PropertyColor.RED, PropertyColor.YELLOW));
        ActionCard doubleRent = new ActionCard("Double The Rent", 1, ActionType.DOUBLE_RENT);
        currentPlayer.draw(invalidRentCard);
        currentPlayer.draw(doubleRent);
        currentPlayer.receivePropertyPayment(new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        assertFalse(GuiMoveAvailability.controlsFor(game, doubleRent).action());
    }

    private Game actionGame() {
        Game game = new Game(
                List.of(new HumanPlayer("Alice"), new HumanPlayer("Bob")),
                new DeckFactory().createPlayableDeck());
        TurnManager turnManager = new TurnManager();
        turnManager.startGame(game);
        turnManager.drawForTurn(game);
        for (Card card : game.getCurrentPlayer().getHand()) {
            game.getCurrentPlayer().bank(card);
        }
        return game;
    }
}
