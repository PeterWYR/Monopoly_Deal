package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;

import java.util.Objects;
import java.util.UUID;

/**
 * Base class for all cards: holds the identity and fields shared by every card type.
 *
 * <p>Each card is given a random UUID at construction so two otherwise-identical cards
 * (e.g. two "1M" money cards) remain distinguishable. Equality and hashing are based
 * solely on that id, which lets cards be tracked reliably inside collections as they
 * move between a player's hand, bank and property board.</p>
 */
public abstract class AbstractCard implements Card {
    private final String cardId;
    private final String name;
    private final CardType type;
    private final int monetaryValue;

    protected AbstractCard(String name, CardType type, int monetaryValue) {
        // Identity is assigned here, not by callers, so every card instance is globally unique.
        this.cardId = UUID.randomUUID().toString();
        this.name = Objects.requireNonNull(name, "name");
        this.type = Objects.requireNonNull(type, "type");
        if (monetaryValue < 0) {
            throw new IllegalArgumentException("monetaryValue must be non-negative");
        }
        this.monetaryValue = monetaryValue;
    }

    @Override
    public String getCardId() {
        return cardId;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public CardType getType() {
        return type;
    }

    @Override
    public int getMonetaryValue() {
        return monetaryValue;
    }

    // Identity-based equality: a card equals only itself, regardless of name/type/value.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbstractCard that)) return false;
        return getCardId().equals(that.getCardId());
    }

    @Override
    public int hashCode() {
        return cardId.hashCode();
    }


    @Override
    public String toString() {
        return name + " [" + type + ", value=" + monetaryValue + "]";
    }
}
