package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;

/**
 * Common contract for every card in the game.
 *
 * <p>The card model is a small type hierarchy rooted at this interface: all concrete
 * cards extend {@link AbstractCard}, which supplies identity and the shared fields,
 * while subtypes ({@link PropertyCard}, {@link WildCard}, {@link ActionCard},
 * {@link MoneyCard}, ...) add the data specific to their role. Game logic dispatches
 * on {@link #getType()} (and {@code instanceof}) rather than storing behaviour on the
 * card itself, keeping the cards as plain data and the rules in the service layer.</p>
 */
public interface Card {
    String getCardId();

    String getName();

    CardType getType();

    int getMonetaryValue();
}
