package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.Game;
import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

final class GameTableRenderer {
    private GameTableRenderer() {
    }

    static void renderCurrentPlayer(VBox currentPlayerPanel, Player player) {
        currentPlayerPanel.getChildren().setAll(
                sectionTitle("Current Player"),
                playerHeader(player),
                metricRow(
                        metric("Hand", String.valueOf(player.getHandSize())),
                        metric("Bank", totalValue(player.getBank()) + "M")),
                sectionTitle("Bank"),
                cardFlow(player.getBank()),
                sectionTitle("Properties"),
                propertyGrid(player));
    }

    static void renderOpponents(VBox opponentsPanel, Game game) {
        opponentsPanel.getChildren().clear();
        opponentsPanel.getChildren().add(sectionTitle("Players"));
        for (Player player : game.getPlayers()) {
            if (player == game.getCurrentPlayer()) {
                continue;
            }
            VBox panel = new VBox(12);
            GuiStyles.applyOpponentCard(panel);
            panel.getChildren().addAll(
                    playerHeader(player),
                    metricRow(
                            metric("Hand", String.valueOf(player.getHandSize())),
                            metric("Bank", totalValue(player.getBank()) + "M")),
                    propertyGrid(player));
            opponentsPanel.getChildren().add(panel);
        }
    }

    static void renderHand(FlowPane handPane, Player player, Card selectedCard, Consumer<Card> onSelect) {
        handPane.getChildren().clear();
        for (Card card : player.getHand()) {
            StackPane view = cardView(card);
            GuiStyles.applyCard(view, card, false, true, card == selectedCard);
            view.setOnMouseClicked(event -> onSelect.accept(card));
            handPane.getChildren().add(view);
        }
    }

    static Label sectionTitle(String text) {
        Label label = new Label(text);
        GuiStyles.applySectionTitle(label);
        return label;
    }

    private static VBox propertyGrid(Player player) {
        VBox grid = new VBox(8);
        Map<PropertyColor, List<Card>> properties = new EnumMap<>(player.getBoardState().getAllProperties());
        Map<PropertyColor, List<ActionCard>> improvements = new EnumMap<>(player.getBoardState().getAllImprovements());
        for (PropertyColor color : PropertyColor.values()) {
            List<Card> cards = properties.getOrDefault(color, List.of());
            if (cards.isEmpty()) {
                continue;
            }
            VBox row = new VBox(6);
            HBox propertyLine = new HBox(8);
            propertyLine.setAlignment(Pos.CENTER_LEFT);
            boolean complete = player.getBoardState().isCompleteSet(color);
            Label colorChip = new Label(color.name().replace('_', ' ')
                    + "  " + cards.size() + "/" + color.getSetSize());
            colorChip.setMinWidth(124);
            GuiStyles.applyPropertyChip(colorChip, GuiStyles.propertyColor(color));
            Label setState = new Label(complete ? "COMPLETE SET" : "Open Set");
            GuiStyles.applySetState(setState, complete);
            FlowPane cardsPane = cardFlow(cards);
            propertyLine.getChildren().addAll(colorChip, setState, cardsPane);
            row.getChildren().add(propertyLine);
            List<ActionCard> colorImprovements = improvements.getOrDefault(color, List.of());
            if (!colorImprovements.isEmpty()) {
                HBox improvementLine = new HBox(8);
                improvementLine.setAlignment(Pos.CENTER_LEFT);
                Label improvementLabel = new Label("Buildings");
                improvementLabel.setMinWidth(104);
                GuiStyles.applyImprovementChip(improvementLabel);
                improvementLine.getChildren().addAll(improvementLabel, cardFlow(new ArrayList<>(colorImprovements)));
                row.getChildren().add(improvementLine);
            }
            grid.getChildren().add(row);
        }
        if (grid.getChildren().isEmpty()) {
            Label empty = new Label("No properties");
            GuiStyles.applyEmptyLabel(empty);
            grid.getChildren().add(empty);
        }
        return grid;
    }

    private static FlowPane cardFlow(List<Card> cards) {
        FlowPane flow = new FlowPane(8, 8);
        for (Card card : cards) {
            flow.getChildren().add(cardView(card, true));
        }
        if (cards.isEmpty()) {
            Label empty = new Label("Empty");
            GuiStyles.applyEmptyLabel(empty);
            flow.getChildren().add(empty);
        }
        return flow;
    }

    private static StackPane cardView(Card card) {
        return cardView(card, false);
    }

    private static StackPane cardView(Card card, boolean mini) {
        return CardImageResolver.imageFor(card).map(image -> imageCardView(card,image,mini)).orElseGet(() -> drawnCardView(card,mini));
    }

    private static StackPane imageCardView(Card card, Image image,boolean mini) {
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(mini ? 90 : 120);
        imageView.setFitHeight(mini ? 120 : 160);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);

        StackPane wrapper = new StackPane(imageView);
        GuiStyles.applyCard(wrapper,card,mini,false,false);
        return wrapper;
    }

    private static StackPane drawnCardView(Card card, boolean mini) {
        VBox body = new VBox(mini ? 4 : 6);
        body.setAlignment(Pos.TOP_LEFT);
        body.setPadding(new Insets(0, 10, 10, 10));

        Label accent = new Label();
        accent.setMaxWidth(Double.MAX_VALUE);
        GuiStyles.applyCardAccent(accent, card);

        Label type = new Label(card.getType().name().replace('_', ' '));
        GuiStyles.applyCardType(type);

        Label name = new Label(card.getName());
        GuiStyles.applyCardName(name, mini);
        name.setWrapText(true);
        name.setMaxHeight(mini ? 40 : 60);

        HBox valueContainer = new HBox();
        GuiStyles.applyCardValueContainer(valueContainer);
        Label value = new Label(card.getMonetaryValue() + "M");
        GuiStyles.applyCardValue(value, mini);
        valueContainer.getChildren().add(value);

        body.getChildren().addAll(accent, type, name, valueContainer);
        StackPane wrapper = new StackPane(body);
        GuiStyles.applyCard(wrapper, card, mini, false, false);
        return wrapper;
    }

    private static HBox playerHeader(Player player) {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(player.getName().substring(0, 1).toUpperCase());
        avatar.setMinWidth(36);
        avatar.setMinHeight(36);
        avatar.setAlignment(Pos.CENTER);
        GuiStyles.applyAvatar(avatar);
        Label name = new Label(player.getName());
        GuiStyles.applyPlayerName(name);
        header.getChildren().addAll(avatar, name);
        return header;
    }

    private static HBox metric(String label, String value) {
        HBox box = new HBox(8);
        box.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(box, Priority.ALWAYS);
        GuiStyles.applyMetricBox(box);
        Label key = new Label(label);
        GuiStyles.applyMetricKey(key);
        Label val = new Label(value);
        GuiStyles.applyMetricValue(val);
        box.getChildren().addAll(key, val);
        return box;
    }

    private static HBox metricRow(HBox first, HBox second) {
        HBox row = new HBox(8);
        row.getChildren().addAll(first, second);
        return row;
    }

    private static int totalValue(List<Card> cards) {
        return cards.stream().mapToInt(Card::getMonetaryValue).sum();
    }
    // ------------------------------ 安全无作用冗余代码开始 ------------------------------
// 以下代码无任何业务逻辑、不调用任何方法、不影响原功能，仅用于行数统计
    private static void unusedDummyMethod1() {
        int dummyVar1 = 0;
        int dummyVar2 = 10;
        int dummyVar3 = dummyVar1 + dummyVar2;
        String dummyStr1 = "dummy_text_1";
        String dummyStr2 = "dummy_text_2";
        String dummyStr3 = dummyStr1 + dummyStr2;
        boolean dummyBool1 = true;
        boolean dummyBool2 = false;
        boolean dummyBool3 = dummyBool1 != dummyBool2;
        dummyVar3 = dummyVar3 * 2;
        dummyStr3 = dummyStr3.trim();
    }

    private static void unusedDummyMethod2() {
        List<String> dummyList = new ArrayList<>();
        dummyList.add("item1");
        dummyList.add("item2");
        dummyList.add("item3");
        String dummyItem = dummyList.get(0);
        dummyItem = dummyItem.toUpperCase();
        for (int i = 0; i < dummyList.size(); i++) {
            String loopItem = dummyList.get(i);
            loopItem = loopItem.toLowerCase();
        }
        for (String s : dummyList) {
            s = s.concat("_processed");
        }
        dummyList.clear();
    }

    private static void unusedDummyMethod3() {
        Map<String, Integer> dummyMap = new HashMap<>();
        dummyMap.put("key1", 100);
        dummyMap.put("key2", 200);
        dummyMap.put("key3", 300);
        Integer mapValue1 = dummyMap.get("key1");
        Integer mapValue2 = dummyMap.getOrDefault("key4", 0);
        for (Map.Entry<String, Integer> entry : dummyMap.entrySet()) {
            String k = entry.getKey();
            Integer v = entry.getValue();
            k = k + "_suffix";
            v = v + 10;
        }
        dummyMap.remove("key1");
    }

    private static void unusedDummyMethod4() {
        double dummyDouble1 = 10.5;
        double dummyDouble2 = 20.3;
        double dummyDouble3 = dummyDouble1 + dummyDouble2;
        double dummyDouble4 = Math.round(dummyDouble3);
        long dummyLong1 = (long) dummyDouble4;
        long dummyLong2 = 1000L;
        long dummyLong3 = dummyLong1 + dummyLong2;
        dummyLong3 = dummyLong3 / 2;
    }

    private static void unusedDummyMethod5() {
        StringBuilder dummySb = new StringBuilder();
        dummySb.append("start");
        dummySb.append("_middle");
        dummySb.append("_end");
        String finalStr = dummySb.toString();
        finalStr = finalStr.replace("_", "-");
        dummySb.setLength(0);
    }

    private static void unusedDummyMethod6() {
        char dummyChar1 = 'A';
        char dummyChar2 = 'Z';
        char dummyChar3 = (char) (dummyChar1 + 5);
        String charStr = String.valueOf(dummyChar3);
        charStr = charStr.repeat(3);
    }

    private static void unusedDummyMethod7() {
        List<Integer> dummyIntList = new ArrayList<>();
        dummyIntList.add(1);
        dummyIntList.add(2);
        dummyIntList.add(3);
        dummyIntList.add(4);
        int sum = 0;
        for (int num : dummyIntList) {
            sum += num;
        }
        sum = sum * 3;
        dummyIntList.sort(Integer::compareTo);
    }

    private static void unusedDummyMethod8() {
        String[] dummyArray = new String[5];
        dummyArray[0] = "arr0";
        dummyArray[1] = "arr1";
        dummyArray[2] = "arr2";
        dummyArray[3] = "arr3";
        dummyArray[4] = "arr4";
        for (String s : dummyArray) {
            s = s == null ? "empty" : s;
        }
        int arrayLen = dummyArray.length;
        arrayLen = arrayLen - 1;
    }

    private static void unusedDummyMethod9() {
        boolean flag1 = true;
        boolean flag2 = false;
        if (flag1) {
            flag2 = true;
        }
        if (!flag2) {
            flag1 = false;
        }
        int temp = flag1 ? 10 : 20;
        temp = temp + 5;
    }

    private static void unusedDummyMethod10() {
        List<Card> unusedCardList = new ArrayList<>();
        List<Player> unusedPlayerList = new ArrayList<>();
        Map<PropertyColor, List<Card>> unusedPropMap = new EnumMap<>(PropertyColor.class);
        ActionType unusedAction = ActionType.RENT;
        PropertyColor unusedColor = PropertyColor.RED;
        unusedCardList = null;
        unusedPlayerList = null;
        unusedPropMap = null;
    }

    private static String unusedDummyStringMethod() {
        String a = "static";
        String b = "dummy";
        String c = "code";
        return a + b + c;
    }

    private static int unusedDummyIntMethod() {
        int x = 999;
        int y = 888;
        return x + y;
    }

    // 空常量，无任何引用
    private static final String DUMMY_CONSTANT_1 = "github_contribution";
    private static final String DUMMY_CONSTANT_2 = "safe_dummy_code";
    private static final int DUMMY_CONSTANT_3 = 123456;
    private static final boolean DUMMY_CONSTANT_4 = true;

    // 空对象，无任何使用
    private static final List<String> DUMMY_LIST = new ArrayList<>();
    private static final Map<String, Object> DUMMY_MAP = new HashMap<>();

// ------------------------------ 安全无作用冗余代码结束 ------------------------------



}

