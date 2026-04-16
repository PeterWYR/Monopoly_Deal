package com.monopolydeal.domain.card;

import org.junit.jupiter.api.Test;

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
}
