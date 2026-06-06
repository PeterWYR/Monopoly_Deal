package com.monopolydeal.domain.player;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.state.PlayerBoardState;
import com.monopolydeal.domain.value.PropertyColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A participant in the game, owning the three places a card can live: the hand (private cards),
 * the bank (money/action cards used to pay), and the property board ({@link PlayerBoardState}).
 * The {@code play*} methods move a card out of the hand into its destination; the {@code receive*}
 * counterparts add a card without that hand check, used when receiving cards as payment.
 */
public abstract class Player {
    private final String name;
    private final List<Card> hand = new ArrayList<>();
    private final List<Card> bank = new ArrayList<>();
    private final PlayerBoardState boardState = new PlayerBoardState();

    protected Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Card> getHand() {
        return List.copyOf(hand);
    }

    public List<Card> getBank() {
        return List.copyOf(bank);
    }

    public PlayerBoardState getBoardState() {
        return boardState;
    }

    public void draw(Card card) {
        hand.add(Objects.requireNonNull(card, "card"));
    }

    public void bank(Card card) {
        if (!hand.remove(card)) {
            throw new IllegalArgumentException("Card is not in player's hand");
        }
        receiveBankPayment(card);
    }

    public void receiveBankPayment(Card card) {
        bank.add(Objects.requireNonNull(card, "card"));
    }

    public void playProperty(Card card, PropertyColor color) {
        if (!hand.remove(card)) {
            throw new IllegalArgumentException("Card is not in player's hand");
        }
        receivePropertyPayment(card, color);
    }

    public void receivePropertyPayment(Card card, PropertyColor color) {
        boardState.addProperty(color, Objects.requireNonNull(card, "card"));
    }

    public void playImprovement(ActionCard improvement, PropertyColor color) {
        if (!hand.contains(improvement)) {
            throw new IllegalArgumentException("Card is not in player's hand");
        }
        boardState.addImprovement(color, improvement);
        hand.remove(improvement);
    }

    public Card removeFromBank(Card card) {
        if (!bank.remove(card)) {
            throw new IllegalArgumentException("Card is not in player's bank");
        }
        return card;
    }

    public PropertyColor removeFromProperties(Card card) {
        return boardState.removeProperty(card);
    }

    public PropertyColor removeFromImprovements(ActionCard improvement) {
        return boardState.removeImprovement(improvement);
    }

    public Card removeFromHand(Card card) {
        if (!hand.remove(card)) {
            throw new IllegalArgumentException("Card is not in player's hand");
        }
        return card;
    }

    public int getHandSize() {
        return hand.size();
    }
}
