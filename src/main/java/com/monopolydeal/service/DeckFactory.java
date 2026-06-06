package com.monopolydeal.service;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.CardCatalog;
import com.monopolydeal.domain.card.Deck;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Factory that takes the catalogue's playable cards, shuffles them, and wraps them in a {@link Deck}. */
public class DeckFactory {
    public Deck createPlayableDeck() {
        List<Card> cards = new ArrayList<>(CardCatalog.getInstance().createPlayableDeck());
        Collections.shuffle(cards);
        return new Deck(cards);
    }
}
