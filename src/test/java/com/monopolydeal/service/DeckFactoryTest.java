package com.monopolydeal.service;

import com.monopolydeal.domain.card.Deck;
import com.monopolydeal.domain.value.CardType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeckFactoryTest {

    @Test
    void shouldCreatePlayableDeckWithoutRuleCards() {
        Deck deck = new DeckFactory().createPlayableDeck();

        assertEquals(106, deck.size());
        long ruleCards = deck.snapshot().stream()
                .filter(card -> card.getType() == CardType.RULE)
                .count();
        assertEquals(0, ruleCards);
    }

    @Test
    void shouldRemoveOneCardWhenDrawing() {
        Deck deck = new DeckFactory().createPlayableDeck();

        deck.draw();

        assertEquals(105, deck.size());
    }

}
