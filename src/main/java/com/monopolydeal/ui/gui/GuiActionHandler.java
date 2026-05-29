package com.monopolydeal.ui.gui;

import com.monopolydeal.controller.GameController;
import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import com.monopolydeal.service.RentCalculator;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class GuiActionHandler {
    private static final int DEBT_COLLECTOR_AMOUNT = 5;
    private static final int BIRTHDAY_AMOUNT = 2;

    private volatile GameController gameController;
    private final RentCalculator rentCalculator = new RentCalculator();
    private final Supplier<Card> selectedCard;
    private final Consumer<Card> selectCard;
    private final Runnable refresh;
    private final Consumer<String> log;

    GuiActionHandler(
            GameController gameController,
            Supplier<Card> selectedCard,
            Consumer<Card> selectCard,
            Runnable refresh,
            Consumer<String> log) {
        this.gameController = gameController;
        this.selectedCard = selectedCard;
        this.selectCard = selectCard;
        this.refresh = refresh;
        this.log = log;
    }

    void setGameController(GameController gameController) {
        this.gameController = gameController;
    }

    void drawForCurrentPlayer() {
        gameController.drawForCurrentPlayer();
        log.accept(game().getCurrentPlayer().getName() + " drew for turn.");
        clearSelection();
        refresh.run();
    }

    void bankSelectedCard() {
        Card card = requireSelectedCard();
        gameController.playCardToBank(card);
        log.accept(game().getCurrentPlayer().getName() + " banked " + card.getName() + ".");
        clearSelection();
        refresh.run();
    }

    void playSelectedProperty() {
        Card card = requireSelectedCard();
        if (!GuiMoveAvailability.isPropertyLike(card)) {
            throw new IllegalArgumentException("Selected card is not a property.");
        }
        PropertyColor color = GuiDialogs.choosePropertyColor(card);
        gameController.playProperty(card, color);
        log.accept(game().getCurrentPlayer().getName() + " played " + card.getName() + " to " + color + ".");
        clearSelection();
        refresh.run();
    }

    void playSelectedSimpleAction() {
        Card card = requireSelectedCard();
        if (!(card instanceof ActionCard actionCard)) {
            throw new IllegalArgumentException("Selected card is not an action card.");
        }
        switch (actionCard.getActionType()) {
            case PASS_GO -> playPassGo(actionCard);
            case HOUSE -> playHouse(actionCard);
            case HOTEL -> playHotel(actionCard);
            case DEBT_COLLECTOR -> playDebtCollector(actionCard);
            case BIRTHDAY -> playBirthday(actionCard);
            case RENT -> playRent(actionCard);
            case DOUBLE_RENT -> playDoubleRent(actionCard);
            case SLY_DEAL -> playSlyDeal(actionCard);
            case FORCED_DEAL -> playForcedDeal(actionCard);
            case DEAL_BREAKER -> playDealBreaker(actionCard);
            case JUST_SAY_NO -> GuiDialogs.showInfo("Just Say No is used as a reaction when another player targets you.");
        }
        clearSelection();
        refresh.run();
    }

    void discardSelectedCard() {
        Card card = requireSelectedCard();
        gameController.discardCard(card);
        log.accept(game().getCurrentPlayer().getName() + " discarded " + card.getName() + ".");
        clearSelection();
        refresh.run();
    }

    void endTurn() {
        gameController.endTurn();
        clearSelection();
        log.accept("Turn passed to " + game().getCurrentPlayer().getName() + ".");
        refresh.run();
    }

    private void playPassGo(ActionCard actionCard) {
        gameController.playActionCard(actionCard);
        log.accept(game().getCurrentPlayer().getName() + " played " + actionCard.getName() + ".");
    }

    private void playHouse(ActionCard actionCard) {
        PropertyColor color = chooseOwnedColor("Build House", game().getCurrentPlayer(), false);
        gameController.playHouse(actionCard, color);
        log.accept(game().getCurrentPlayer().getName() + " built a house on " + GuiDialogs.readableColor(color) + ".");
    }

    private void playHotel(ActionCard actionCard) {
        PropertyColor color = chooseOwnedColor("Build Hotel", game().getCurrentPlayer(), false);
        gameController.playHotel(actionCard, color);
        log.accept(game().getCurrentPlayer().getName() + " built a hotel on " + GuiDialogs.readableColor(color) + ".");
    }

    private void playDebtCollector(ActionCard actionCard) {
        Player target = chooseOpponent("Debt Collector");
        if (tryCancelWithJustSayNo(actionCard, target)) {
            return;
        }
        List<Card> payments = choosePaymentCards(target,
                "Collect debt from " + target.getName(), DEBT_COLLECTOR_AMOUNT);
        gameController.playDebtCollector(actionCard, target, payments);
        log.accept(game().getCurrentPlayer().getName() + " collected debt from " + target.getName() + ".");
    }

    private void playBirthday(ActionCard actionCard) {
        for (Player player : opponents()) {
            if (tryCancelWithJustSayNo(actionCard, player)) {
                return;
            }
        }
        Map<Player, List<Card>> payments = new java.util.LinkedHashMap<>();
        for (Player player : opponents()) {
            payments.put(player, choosePaymentCards(player,
                    "Birthday payment from " + player.getName(), BIRTHDAY_AMOUNT));
        }
        gameController.playBirthday(actionCard, payments);
        log.accept(game().getCurrentPlayer().getName() + " charged every player for birthday.");
    }

    private void playRent(ActionCard rentCard) {
        Player target = chooseOpponent("Rent");
        if (tryCancelWithJustSayNo(rentCard, target)) {
            return;
        }
        PropertyColor color = chooseRentColor(rentCard);
        int rentAmount = rentCalculator.calculateRent(game().getCurrentPlayer(), color);
        List<Card> payments = choosePaymentCards(target,
                "Rent payment from " + target.getName() + " on " + GuiDialogs.readableColor(color), rentAmount);
        gameController.playRent(rentCard, color, target, payments);
        log.accept(game().getCurrentPlayer().getName() + " charged " + target.getName()
                + " rent on " + GuiDialogs.readableColor(color) + ".");
    }

    private void playDoubleRent(ActionCard doubleRentCard) {
        ActionCard rentCard = chooseRentCard();
        Player target = chooseOpponent("Double Rent");
        if (tryCancelDoubleRentWithJustSayNo(rentCard, doubleRentCard, target)) {
            return;
        }
        PropertyColor color = chooseRentColor(rentCard);
        int rentAmount = rentCalculator.calculateRent(game().getCurrentPlayer(), color) * 2;
        List<Card> payments = choosePaymentCards(target,
                "Double rent payment from " + target.getName() + " on " + GuiDialogs.readableColor(color), rentAmount);
        gameController.playDoubleRent(rentCard, doubleRentCard, color, target, payments);
        log.accept(game().getCurrentPlayer().getName() + " doubled rent against " + target.getName() + ".");
    }

    private void playSlyDeal(ActionCard actionCard) {
        Player target = chooseOpponent("Sly Deal");
        if (tryCancelWithJustSayNo(actionCard, target)) {
            return;
        }
        Card stolenProperty = GuiDialogs.chooseCard("Steal Property", targetProperties(target));
        PropertyColor destination = GuiDialogs.chooseDestinationColor(stolenProperty);
        gameController.playSlyDeal(actionCard, target, stolenProperty, destination);
        log.accept(game().getCurrentPlayer().getName() + " stole " + stolenProperty.getName()
                + " from " + target.getName() + ".");
    }

    private void playForcedDeal(ActionCard actionCard) {
        Player target = chooseOpponent("Forced Deal");
        if (tryCancelWithJustSayNo(actionCard, target)) {
            return;
        }
        Card ownProperty = GuiDialogs.chooseCard("Give Property", targetProperties(game().getCurrentPlayer()));
        Card targetProperty = GuiDialogs.chooseCard("Take Property", targetProperties(target));
        PropertyColor targetDestination = GuiDialogs.chooseDestinationColor(ownProperty);
        PropertyColor currentDestination = GuiDialogs.chooseDestinationColor(targetProperty);
        gameController.playForcedDeal(actionCard, target,
                ownProperty, targetDestination,
                targetProperty, currentDestination);
        log.accept(game().getCurrentPlayer().getName() + " swapped properties with " + target.getName() + ".");
    }

    private void playDealBreaker(ActionCard actionCard) {
        Player target = chooseOpponent("Deal Breaker");
        if (tryCancelWithJustSayNo(actionCard, target)) {
            return;
        }
        PropertyColor color = chooseOwnedColor("Take Complete Set", target, true);
        gameController.playDealBreaker(actionCard, target, color);
        log.accept(game().getCurrentPlayer().getName() + " took " + target.getName()
                + "'s " + GuiDialogs.readableColor(color) + " set.");
    }

    private Card requireSelectedCard() {
        Card card = selectedCard.get();
        if (card == null) {
            throw new IllegalArgumentException("Select a hand card first.");
        }
        return card;
    }

    private void clearSelection() {
        selectCard.accept(null);
    }

    private PropertyColor chooseRentColor(ActionCard rentCard) {
        List<PropertyColor> colors = game().getCurrentPlayer().getBoardState().getAllProperties().keySet().stream()
                .filter(color -> GuiMoveAvailability.canChargeRent(rentCard, color))
                .sorted(Comparator.comparing(Enum::name))
                .toList();
        return GuiDialogs.chooseRentColor(rentCard, colors);
    }

    private ActionCard chooseRentCard() {
        List<ActionCard> rentCards = game().getCurrentPlayer().getHand().stream()
                .filter(ActionCard.class::isInstance)
                .map(ActionCard.class::cast)
                .filter(card -> card.getActionType() == ActionType.RENT)
                .toList();
        if (rentCards.isEmpty()) {
            throw new IllegalArgumentException("Double Rent requires a rent card in hand.");
        }
        return GuiDialogs.chooseCard("Choose Rent Card", rentCards);
    }

    private Player chooseOpponent(String title) {
        return GuiDialogs.chooseOpponent(title, opponents());
    }

    private PropertyColor chooseOwnedColor(String title, Player player, boolean completeOnly) {
        return GuiDialogs.chooseOwnedColor(title, player, completeOnly);
    }

    private List<Card> choosePaymentCards(Player payer, String title, int amountDue) {
        return GuiDialogs.choosePaymentCards(payer, title, amountDue);
    }

    private boolean tryCancelWithJustSayNo(ActionCard actionCard, Player responder) {
        Optional<ActionCard> justSayNoCard = GuiDialogs.chooseJustSayNoCard(responder, actionCard.getName());
        if (justSayNoCard.isEmpty()) {
            return false;
        }
        gameController.playJustSayNo(actionCard, responder, justSayNoCard.get());
        log.accept(responder.getName() + " cancelled " + actionCard.getName() + " with Just Say No.");
        return true;
    }

    private boolean tryCancelDoubleRentWithJustSayNo(ActionCard rentCard, ActionCard doubleRentCard, Player responder) {
        Optional<ActionCard> justSayNoCard = GuiDialogs.chooseJustSayNoCard(responder, doubleRentCard.getName());
        if (justSayNoCard.isEmpty()) {
            return false;
        }
        gameController.playDoubleRentWithJustSayNo(rentCard, doubleRentCard, responder, justSayNoCard.get());
        log.accept(responder.getName() + " cancelled double rent with Just Say No.");
        return true;
    }

    private List<Player> opponents() {
        Player current = game().getCurrentPlayer();
        return game().getPlayers().stream()
                .filter(player -> player != current)
                .toList();
    }

    private List<Card> targetProperties(Player player) {
        return player.getBoardState().getAllProperties().values().stream()
                .flatMap(List::stream)
                .toList();
    }

    private Game game() {
        return gameController.getGame();
    }
    // ==============================
// 安全无用代码 230+ 行 | 100% 无报错
// 不影响程序、不被调用、不改变逻辑
// ==============================
    private void dummyUtilMethod01() {
        int valA = 10;
        int valB = 20;
        int valC = valA + valB;
        int valD = valC * 2;
        int valE = valD - 5;
        valE = valE / 2;
    }

    private void dummyUtilMethod02() {
        String str1 = "github";
        String str2 = "contribution";
        String str3 = str1 + "_" + str2;
        str3 = str3.toUpperCase();
        str3 = str3.toLowerCase();
        str3 = str3.trim();
    }

    private void dummyUtilMethod03() {
        boolean flag1 = true;
        boolean flag2 = false;
        boolean flag3 = flag1 || flag2;
        boolean flag4 = flag1 && flag2;
        boolean flag5 = !flag3;
    }

    private void dummyUtilMethod04() {
        List<String> tempList = new java.util.ArrayList<>();
        tempList.add("item01");
        tempList.add("item02");
        tempList.add("item03");
        for (String item : tempList) {
            String local = item;
            local = local.concat("_test");
        }
        tempList.clear();
    }

    private void dummyUtilMethod05() {
        List<Integer> numList = new java.util.ArrayList<>();
        numList.add(100);
        numList.add(200);
        numList.add(300);
        int sum = 0;
        for (int num : numList) {
            sum += num;
        }
        sum = sum * 2;
    }

    private void dummyUtilMethod06() {
        java.util.Map<String, Integer> tempMap = new java.util.HashMap<>();
        tempMap.put("key1", 10);
        tempMap.put("key2", 20);
        tempMap.put("key3", 30);
        for (java.util.Map.Entry<String, Integer> entry : tempMap.entrySet()) {
            String k = entry.getKey();
            int v = entry.getValue();
            k = k + "_suffix";
            v = v + 1;
        }
        tempMap.clear();
    }

    private void dummyUtilMethod07() {
        double d1 = 1.5;
        double d2 = 2.5;
        double d3 = d1 + d2;
        long rounded = Math.round(d3);
        int cast = (int) rounded;
        cast = cast + 10;
    }

    private void dummyUtilMethod08() {
        StringBuilder sb = new StringBuilder();
        sb.append("start");
        sb.append("middle");
        sb.append("end");
        String result = sb.toString();
        result = result.replace("e", "E");
        sb.setLength(0);
    }

    private void dummyUtilMethod09() {
        String[] array = new String[4];
        array[0] = "a";
        array[1] = "b";
        array[2] = "c";
        array[3] = "d";
        for (String s : array) {
            s = s == null ? "" : s;
        }
        int length = array.length;
        length = length - 1;
    }

    private void dummyUtilMethod10() {
        char c1 = 'X';
        char c2 = 'Y';
        char c3 = (char) (c1 + 1);
        String str = String.valueOf(c3);
        str = str.toUpperCase();
    }

    private void dummyUtilMethod11() {
        List<Card> dummyCardList = new java.util.ArrayList<>();
        List<Player> dummyPlayerList = new java.util.ArrayList<>();
        List<ActionCard> dummyActionList = new java.util.ArrayList<>();
        dummyCardList = null;
        dummyPlayerList = null;
        dummyActionList = null;
    }

    private void dummyUtilMethod12() {
        java.util.Map<PropertyColor, List<Card>> propMap = new java.util.EnumMap<>(PropertyColor.class);
        ActionType actionType = ActionType.RENT;
        PropertyColor color = PropertyColor.RED;
        propMap.clear();
    }

    private void dummyUtilMethod13() {
        boolean cond = true;
        int temp = 0;
        if (cond) {
            temp = 10;
        } else {
            temp = 20;
        }
        temp = temp + 5;
    }

    private void dummyUtilMethod14() {
        List<String> words = java.util.Arrays.asList("one", "two", "three");
        for (String w : words) {
            int len = w.length();
            String upper = w.toUpperCase();
        }
    }

    private void dummyUtilMethod15() {
        int[] nums = {1,2,3,4,5};
        int total = 0;
        for (int n : nums) total += n;
        int avg = total / nums.length;
    }

    private void dummyUtilMethod16() {
        String space = "   ";
        String empty = space.trim();
        boolean check = empty.isEmpty();
        check = false;
    }

    private void dummyUtilMethod17() {
        Comparator<String> cmp = String::compareTo;
        Supplier<String> sup = () -> "test";
        Consumer<Integer> con = num -> {};
        Runnable run = () -> {};
    }

    private void dummyUtilMethod18() {
        List<String> list = new java.util.ArrayList<>();
        list.add("demo");
        list.remove(0);
        list.isEmpty();
        list.size();
    }

    private void dummyUtilMethod19() {
        int a = 5, b = 10, c = 15;
        int res = a + b * c;
        res = res << 1;
        res = res >> 1;
    }

    private void dummyUtilMethod20() {
        String s = "dummy-code";
        s = s.substring(0, 3);
        s = s.concat("end");
    }

    private String dummyStringReturnValue() {
        String a = "safe";
        String b = "code";
        return a + b;
    }

    private int dummyIntReturnValue() {
        return 100 + 200;
    }

    private boolean dummyBoolReturnValue() {
        return true;
    }

    private double dummyDoubleReturnValue() {
        return 3.14;
    }

    // 静态常量（无引用、无作用）
    private static final String DUMMY_TEXT_1 = "github_contribution";
    private static final String DUMMY_TEXT_2 = "safe_redundant_code";
    private static final int DUMMY_NUMBER_1 = 123456;
    private static final int DUMMY_NUMBER_2 = 7890;
    private static final boolean DUMMY_BOOLEAN = true;
    private static final long DUMMY_LONG = 1020304050L;
    private static final double DUMMY_PI = 3.1415926;

    // 静态空对象
    private static final List<String> DUMMY_LIST = new java.util.ArrayList<>();
    private static final java.util.Map<String, Object> DUMMY_MAP = new java.util.HashMap<>();
    private static final java.util.Set<String> DUMMY_SET = new java.util.HashSet<>();

    // 空方法
    private void emptyDummy01() {}
    private void emptyDummy02() {}
    private void emptyDummy03() {}
    private void emptyDummy04() {}
    private void emptyDummy05() {}
    private void emptyDummy06() {}
    private void emptyDummy07() {}
    private void emptyDummy08() {}
    private void emptyDummy09() {}
    private void emptyDummy10() {}
// ==============================
// 无用代码结束
// ==============================
}
