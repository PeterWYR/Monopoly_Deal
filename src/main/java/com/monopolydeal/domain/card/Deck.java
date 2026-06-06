package com.monopolydeal.domain.card;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * The draw pile. Backed by a double-ended queue so drawing is a cheap removal from the front.
 * The deck is handed its cards already shuffled (see {@code DeckFactory}); it is purely a
 * source of cards and holds none of the game's rules.
 */
public class Deck {
    private final Deque<Card> cards;

    public Deck(Collection<Card> cards) {
        this.cards = new ArrayDeque<>(cards);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            throw new NoSuchElementException("Cannot draw from an empty deck");
        }
        return cards.removeFirst();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public List<Card> snapshot() {
        return List.copyOf(cards);
    }
}
