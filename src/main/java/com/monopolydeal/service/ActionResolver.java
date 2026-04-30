package com.monopolydeal.service;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ActionResolver {
    private static final int PASS_GO_DRAW_COUNT = 2;
    private static final int DEBT_COLLECTOR_AMOUNT = 5;
    private static final int BIRTHDAY_AMOUNT = 2;

    private final PaymentService paymentService;

    public ActionResolver() {
        this(new PaymentService());
    }

    public ActionResolver(PaymentService paymentService) {
        this.paymentService = Objects.requireNonNull(paymentService, "paymentService");
    }

    public void resolve(Game game, ActionCard actionCard) {
        if (actionCard.getActionType() == ActionType.PASS_GO) {
            drawForPassGo(game);
        }
        game.getDiscardPile().addLast(actionCard);
    }

    public void resolveDebtCollector(Game game, ActionCard actionCard, Player target, List<Card> paymentCards) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(paymentCards, "paymentCards");
        if (actionCard.getActionType() != ActionType.DEBT_COLLECTOR) {
            throw new IllegalArgumentException("Action card must be Debt Collector");
        }
        if (target == game.getCurrentPlayer()) {
            throw new IllegalArgumentException("Debt Collector must target another player");
        }

        paymentService.pay(target, game.getCurrentPlayer(), DEBT_COLLECTOR_AMOUNT, paymentCards);
        game.getDiscardPile().addLast(actionCard);
    }

    public void resolveBirthday(Game game, ActionCard actionCard, Map<Player, List<Card>> paymentsByPlayer) {
        Objects.requireNonNull(game, "game");
        Objects.requireNonNull(actionCard, "actionCard");
        Objects.requireNonNull(paymentsByPlayer, "paymentsByPlayer");
        if (actionCard.getActionType() != ActionType.BIRTHDAY) {
            throw new IllegalArgumentException("Action card must be Birthday");
        }

        Player currentPlayer = game.getCurrentPlayer();
        List<Player> payers = game.getPlayers().stream()
                .filter(player -> player != currentPlayer)
                .toList();
        for (Player payer : payers) {
            if (!paymentsByPlayer.containsKey(payer)) {
                throw new IllegalArgumentException("Missing birthday payment for " + payer.getName());
            }
            paymentService.validatePayment(payer, currentPlayer, BIRTHDAY_AMOUNT, paymentsByPlayer.get(payer));
        }

        for (Player payer : payers) {
            paymentService.pay(payer, currentPlayer, BIRTHDAY_AMOUNT, paymentsByPlayer.get(payer));
        }
        game.getDiscardPile().addLast(actionCard);
    }

    private void drawForPassGo(Game game) {
        Player currentPlayer = game.getCurrentPlayer();
        for (int i = 0; i < PASS_GO_DRAW_COUNT && !game.getDeck().isEmpty(); i++) {
            currentPlayer.draw(game.getDeck().draw());
        }
    }
}
