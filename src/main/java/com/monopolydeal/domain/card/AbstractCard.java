package com.monopolydeal.domain.card;

import com.monopolydeal.domain.value.CardType;

import java.util.Objects;
import java.util.UUID;

public abstract class AbstractCard implements Card {
    private final String cardId;
    private final String name;
    private final CardType type;
    private final int monetaryValue;

    protected AbstractCard(String name, CardType type, int monetaryValue) {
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
