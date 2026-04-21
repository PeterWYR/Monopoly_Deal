package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class CardCatalogTest {

    @Test
    void shouldExposeSingletonInstance() {
        assertSame(CardCatalog.getInstance(), CardCatalog.getInstance());
    }

    @Test
    void shouldProvideStarterSampleCards() {
        assertEquals(6, CardCatalog.getInstance().starterSample().size());
    }

    @Test
    void shouldCreateFullDeckWithRuleCards() {
        assertEquals(110, CardCatalog.getInstance().createFullDeck().size());
    }

    @Test
    void shouldCreatePlayableDeckWithoutRuleCards() {
        assertEquals(106, CardCatalog.getInstance().createPlayableDeck().size());
    }

    @Test
    void shouldMatchExpectedCardTypeCounts() {
        Map<CardType, Long> counts = CardCatalog.getInstance().createFullDeck().stream()
                .collect(Collectors.groupingBy(Card::getType, Collectors.counting()));

        assertEquals(4, counts.get(CardType.RULE));
        assertEquals(28, counts.get(CardType.PROPERTY));
        assertEquals(11, counts.get(CardType.WILD_PROPERTY));
        assertEquals(20, counts.get(CardType.MONEY));
        assertEquals(47, counts.get(CardType.ACTION));
    }
}
