package com.monopolydeal.service;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.MoneyCard;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.player.HumanPlayer;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentServiceTest {

    @Test
    void shouldTransferBankCardsToPayeeBank() {
        Player payer = new HumanPlayer("Alice");
        Player payee = new HumanPlayer("Bob");
        Card money = banked(payer, new MoneyCard("Money 5M", 5));

        new PaymentService().pay(payer, payee, 5, List.of(money));

        assertFalse(payer.getBank().contains(money));
        assertTrue(payee.getBank().contains(money));
    }

    @Test
    void shouldAllowOverpaymentBecauseNoChangeIsGiven() {
        Player payer = new HumanPlayer("Alice");
        Player payee = new HumanPlayer("Bob");
        Card money = banked(payer, new MoneyCard("Money 5M", 5));

        new PaymentService().pay(payer, payee, 3, List.of(money));

        assertFalse(payer.getBank().contains(money));
        assertTrue(payee.getBank().contains(money));
    }

    @Test
    void shouldTransferPropertyCardsToPayeeProperties() {
        Player payer = new HumanPlayer("Alice");
        Player payee = new HumanPlayer("Bob");
        Card property = property(payer, new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE),
                PropertyColor.DARK_BLUE);

        new PaymentService().pay(payer, payee, 4, List.of(property));

        assertTrue(payer.getBoardState().getProperties(PropertyColor.DARK_BLUE).isEmpty());
        assertTrue(payee.getBoardState().getProperties(PropertyColor.DARK_BLUE).contains(property));
    }

    @Test
    void shouldTransferImprovementCardsToPayeeBankWhenPaid() {
        Player payer = new HumanPlayer("Alice");
        Player payee = new HumanPlayer("Bob");
        property(payer, new PropertyCard("Park Place", 4, PropertyColor.DARK_BLUE), PropertyColor.DARK_BLUE);
        property(payer, new PropertyCard("Boardwalk", 4, PropertyColor.DARK_BLUE), PropertyColor.DARK_BLUE);
        ActionCard house = new ActionCard("House", 3, ActionType.HOUSE);
        payer.draw(house);
        payer.playImprovement(house, PropertyColor.DARK_BLUE);

        new PaymentService().pay(payer, payee, 3, List.of(house));

        assertTrue(payer.getBoardState().getImprovements(PropertyColor.DARK_BLUE).isEmpty());
        assertTrue(payee.getBank().contains(house));
    }

    @Test
    void shouldRejectPaymentFromHand() {
        Player payer = new HumanPlayer("Alice");
        Player payee = new HumanPlayer("Bob");
        Card moneyInHand = new MoneyCard("Money 5M", 5);
        payer.draw(moneyInHand);

        assertThrows(IllegalArgumentException.class,
                () -> new PaymentService().pay(payer, payee, 5, List.of(moneyInHand)));

        assertTrue(payer.getHand().contains(moneyInHand));
        assertFalse(payee.getBank().contains(moneyInHand));
    }

    @Test
    void shouldRejectPartialPaymentWhenPayerHasEnoughTableValue() {
        Player payer = new HumanPlayer("Alice");
        Player payee = new HumanPlayer("Bob");
        Card one = banked(payer, new MoneyCard("Money 1M", 1));
        Card five = banked(payer, new MoneyCard("Money 5M", 5));

        assertThrows(IllegalArgumentException.class,
                () -> new PaymentService().pay(payer, payee, 5, List.of(one)));

        assertTrue(payer.getBank().contains(one));
        assertTrue(payer.getBank().contains(five));
        assertTrue(payee.getBank().isEmpty());
    }

    @Test
    void shouldAllowPayingAllTableCardsWhenPayerCannotCoverFullAmount() {
        Player payer = new HumanPlayer("Alice");
        Player payee = new HumanPlayer("Bob");
        Card one = banked(payer, new MoneyCard("Money 1M", 1));
        Card two = banked(payer, new MoneyCard("Money 2M", 2));

        new PaymentService().pay(payer, payee, 5, List.of(one, two));

        assertTrue(payer.getBank().isEmpty());
        assertTrue(payee.getBank().contains(one));
        assertTrue(payee.getBank().contains(two));
    }

    @Test
    void shouldAllowEmptyPaymentWhenPayerHasNoTableValue() {
        Player payer = new HumanPlayer("Alice");
        Player payee = new HumanPlayer("Bob");

        new PaymentService().pay(payer, payee, 2, List.of());

        assertTrue(payer.getBank().isEmpty());
        assertTrue(payee.getBank().isEmpty());
    }

    @Test
    void shouldChooseHighestBankCardsNeededForPayment() {
        Player payer = new HumanPlayer("Alice");
        Card one = banked(payer, new MoneyCard("Money 1M", 1));
        Card two = banked(payer, new MoneyCard("Money 2M", 2));
        Card five = banked(payer, new MoneyCard("Money 5M", 5));

        List<Card> selected = new PaymentService().chooseBankPayment(payer, 6);

        assertEquals(List.of(five, two), selected);
        assertFalse(selected.contains(one));
    }

    private Card banked(Player player, Card card) {
        player.draw(card);
        player.bank(card);
        return card;
    }

    private Card property(Player player, Card card, PropertyColor color) {
        player.draw(card);
        player.playProperty(card, color);
        return card;
    }
}
