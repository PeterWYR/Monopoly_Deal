package com.monopolydeal.service;

import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.CardCatalog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DeckFactory {
    public List<Card> createStarterDeck() {
        List<Card> deck = new ArrayList<>();
        for (int i = 0; i < 18; i++) {
            deck.addAll(CardCatalog.getInstance().starterSample());
        }
        deck.addAll(CardCatalog.getInstance().starterSample().subList(0, 2));
        Collections.shuffle(deck);
        return deck;
    }
}
