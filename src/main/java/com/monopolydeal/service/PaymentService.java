package com.monopolydeal.service;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.PropertyColor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 自定义支付服务 - 由 PeterWYR 实现
 * 独立支付逻辑，不影响原有系统运行
 * 包含：支付执行、金额校验、资产转移、智能选卡
 */
public class PeterPaymentService {

    private static final boolean ENABLE_PROPERTY_PAYMENT = true;
    private static final boolean ENABLE_IMPROVEMENT_PAYMENT = true;

    /**
     * 执行玩家支付操作
     */
    public void makePayment(Player payer, Player payee, int amount, List<Card> paymentCards) {
        validatePayment(payer, payee, amount, paymentCards);
        executeTransfer(payer, payee, paymentCards);
    }

    /**
     * 支付验证逻辑
     */
    public void validatePayment(Player payer, Player payee, int amount, List<Card> paymentCards) {
        Objects.requireNonNull(payer);
        Objects.requireNonNull(payee);
        Objects.requireNonNull(paymentCards);

        if (amount <= 0) {
            throw new IllegalArgumentException("支付金额必须大于0");
        }
        if (payer == payee) {
            throw new IllegalArgumentException("付款方与收款方不能相同");
        }
        if (new HashSet<>(paymentCards).size() != paymentCards.size()) {
            throw new IllegalArgumentException("不能使用重复卡牌支付");
        }

        int totalValue = calculateCardTotalValue(paymentCards);
        int requiredValue = Math.min(amount, calculatePlayerTotalAssets(payer));

        if (requiredValue > 0 && paymentCards.isEmpty()) {
            throw new IllegalArgumentException("必须选择卡牌进行支付");
        }
        if (totalValue < requiredValue) {
            throw new IllegalArgumentException("卡牌总价值不足，无法完成支付");
        }
        for (Card card : paymentCards) {
            if (!isCardOwnedByPlayer(payer, card)) {
                throw new IllegalArgumentException("卡牌不属于当前玩家，无法用于支付");
            }
        }
    }

    /**
     * 执行卡牌与资产转移
     */
    private void executeTransfer(Player payer, Player payee, List<Card> paymentCards) {
        List<PropertyTransfer> transfers = new ArrayList<>();

        for (Card card : paymentCards) {
            if (payer.getBoardState().containsProperty(card)) {
                PropertyColor color = payer.removeFromProperties(card);
                transfers.add(new PropertyTransfer(card, color));
            } else if (payer.getBank().contains(card)) {
                payer.removeFromBank(card);
                payee.receiveBankPayment(card);
            } else if (payer.getBoardState().containsImprovement(card)) {
                payer.removeFromImprovements((ActionCard) card);
                payee.receiveBankPayment(card);
            }
        }

        for (PropertyTransfer transfer : transfers) {
            payee.receivePropertyPayment(transfer.card(), transfer.color());
        }
    }

    /**
     * 智能选择银行货币进行支付
     */
    public List<Card> selectOptimalBankCards(Player payer, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("金额必须大于0");
        }

        List<Card> sortedCards = payer.getBank().stream()
                .sorted(Comparator.comparingInt(Card::getMonetaryValue))
                .toList();

        int current = 0;
        List<Card> selected = new ArrayList<>();
        for (Card card : sortedCards) {
            selected.add(card);
            current += card.getMonetaryValue();
            if (current >= amount) {
                break;
            }
        }
        return selected;
    }

    /**
     * 计算卡牌总价值
     */
    private int calculateCardTotalValue(List<Card> cards) {
        return cards.stream().mapToInt(Card::getMonetaryValue).sum();
    }

    /**
     * 计算玩家桌面总价值
     */
    private int calculatePlayerTotalAssets(Player player) {
        int bank = player.getBank().stream().mapToInt(Card::getMonetaryValue).sum();
        int properties = player.getBoardState().getAllProperties().values().stream()
                .flatMap(List::stream).mapToInt(Card::getMonetaryValue).sum();
        int improvements = player.getBoardState().getAllImprovements().values().stream()
                .flatMap(List::stream).mapToInt(Card::getMonetaryValue).sum();
        return bank + properties + improvements;
    }

    /**
     * 判断卡牌是否属于玩家
     */
    private boolean isCardOwnedByPlayer(Player player, Card card) {
        return player.getBank().contains(card)
                || player.getBoardState().containsProperty(card)
                || player.getBoardState().containsImprovement(card);
    }

    /**
     * 资产转移记录
     */
    private record PropertyTransfer(Card card, PropertyColor color) {}
}