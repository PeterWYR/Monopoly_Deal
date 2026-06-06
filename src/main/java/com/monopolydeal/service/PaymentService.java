package com.monopolydeal.service;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Handles settling debts (rent, birthdays, debt collector). In Monopoly Deal a player never
 * pays from their hand — they pay with money in their bank and, if short, with property and
 * improvement cards from the table. Key rules enforced here: you can only owe up to the total
 * value you have on the table ("table value" cap), and you may only pay with tabled cards.
 * {@link #pay} transfers the chosen cards; {@link #validatePayment} checks a proposed payment.
 */
public class PaymentService {
    public void pay(Player payer, Player payee, int amount, List<Card> paymentCards) {
        validatePayment(payer, payee, amount, paymentCards);

        List<TransferredProperty> transferredProperties = new ArrayList<>();
        for (Card card : paymentCards) {
            if (payer.getBank().contains(card)) {
                payer.removeFromBank(card);
                payee.receiveBankPayment(card);
            } else if (payer.getBoardState().containsImprovement(card)) {
                payer.removeFromImprovements((ActionCard) card);
                payee.receiveBankPayment(card);
            } else {
                PropertyColor color = payer.removeFromProperties(card);
                transferredProperties.add(new TransferredProperty(card, color));
            }
        }
        for (TransferredProperty property : transferredProperties) {
            payee.receivePropertyPayment(property.card(), property.color());
        }
    }

    public void validatePayment(Player payer, Player payee, int amount, List<Card> paymentCards) {
        Objects.requireNonNull(payer, "payer");
        Objects.requireNonNull(payee, "payee");
        Objects.requireNonNull(paymentCards, "paymentCards");
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        if (payer == payee) {
            throw new IllegalArgumentException("Payer and payee must be different players");
        }
        Set<Card> uniqueCards = new HashSet<>(paymentCards);
        if (uniqueCards.size() != paymentCards.size()) {
            throw new IllegalArgumentException("Payment cards must not contain duplicates");
        }

        // You can never be forced to pay more than everything you own: cap the debt at table value.
        int requiredAmount = Math.min(amount, getTableValue(payer));
        if (requiredAmount == 0 && !paymentCards.isEmpty()) {
            throw new IllegalArgumentException("Payer has no table value to pay");
        }
        if (requiredAmount > 0 && paymentCards.isEmpty()) {
            throw new IllegalArgumentException("Payment cards must not be empty");
        }
        int offeredAmount = paymentCards.stream().mapToInt(Card::getMonetaryValue).sum();
        if (offeredAmount < requiredAmount) {
            throw new IllegalArgumentException("Payment does not cover the required amount");
        }
        for (Card card : paymentCards) {
            if (!isTabledBy(payer, card)) {
                throw new IllegalArgumentException("Payment can only use cards from payer's table");
            }
        }
    }

    public List<Card> chooseBankPayment(Player payer, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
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

    private int getTableValue(Player player) {
        int bankValue = player.getBank().stream()
                .mapToInt(Card::getMonetaryValue)
                .sum();
        int propertyValue = player.getBoardState().getAllProperties().values().stream()
                .flatMap(List::stream)
                .mapToInt(Card::getMonetaryValue)
                .sum();
        int improvementValue = player.getBoardState().getAllImprovements().values().stream()
                .flatMap(List::stream)
                .mapToInt(Card::getMonetaryValue)
                .sum();
        return bankValue + propertyValue + improvementValue;
    }

    private boolean isTabledBy(Player player, Card card) {
        return player.getBank().contains(card)
                || player.getBoardState().containsProperty(card)
                || player.getBoardState().containsImprovement(card);
    }

    private record TransferredProperty(Card card, PropertyColor color) {
    }
}
