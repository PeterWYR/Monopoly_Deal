package com.monopolydeal.service;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;

import java.util.Comparator;
import java.util.List;

public class PaymentService {
    public List<Card> chooseBankPayment(Player payer, int amount) {
        int paid = 0;
        List<Card> selected = payer.getBank().stream()
                .sorted(Comparator.comparingInt(Card::getMonetaryValue).reversed())
                .toList();
        for (Card card : selected) {
            paid += card.getMonetaryValue();
            if (paid >= amount) {
                break;
            }
        }
        return selected.stream()
                .limit(countCardsNeeded(selected, amount))
                .toList();
    }

    private long countCardsNeeded(List<Card> cards, int amount) {
        int paid = 0;
        long count = 0;
        for (Card card : cards) {
            paid += card.getMonetaryValue();
            count++;
            if (paid >= amount) {
                return count;
            }
        }
        return count;
    }
}
