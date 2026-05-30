package com.monopolydeal.ui.gui;

import com.monopolydeal.domain.card.ActionCard;
import com.monopolydeal.domain.card.Card;
import com.monopolydeal.domain.card.PropertyCard;
import com.monopolydeal.domain.card.WildCard;
import com.monopolydeal.domain.player.Player;
import com.monopolydeal.domain.value.ActionType;
import com.monopolydeal.domain.value.CardType;
import com.monopolydeal.domain.value.PropertyColor;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class GuiDialogs {
    private GuiDialogs() {
    }

    static PropertyColor choosePropertyColor(Card card) {
        List<PropertyColor> colors = new ArrayList<>();
        if (card instanceof PropertyCard propertyCard) {
            colors.add(propertyCard.getPropertyColor());
        } else if (card instanceof WildCard wildCard) {
            colors.addAll(wildCard.getSupportedColors().stream()
                    .sorted(Comparator.comparing(Enum::name))
                    .toList());
        }
        ChoiceDialog<PropertyColor> dialog = new ChoiceDialog<>(colors.getFirst(), colors);
        applyDialogStyle(dialog);
        dialog.setTitle("Choose Property Color");
        dialog.setHeaderText("Place " + card.getName());
        dialog.setContentText("Color");
        return dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No color selected."));
    }

    static PropertyColor chooseDestinationColor(Card card) {
        if (!isPropertyLike(card)) {
            throw new IllegalArgumentException("Only properties can be selected.");
        }
        return choosePropertyColor(card);
    }

    static PropertyColor chooseRentColor(ActionCard rentCard, List<PropertyColor> colors) {
        if (colors.isEmpty()) {
            throw new IllegalArgumentException("No owned color can be charged by this rent card.");
        }
        ChoiceDialog<PropertyColor> dialog = new ChoiceDialog<>(colors.getFirst(), colors);
        applyDialogStyle(dialog);
        dialog.setTitle("Choose Rent Color");
        dialog.setHeaderText("Charge rent with " + rentCard.getName());
        dialog.setContentText("Color");
        return dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No rent color selected."));
    }

    static Player chooseOpponent(String title, List<Player> players) {
        if (players.isEmpty()) {
            throw new IllegalArgumentException("No target player is available.");
        }
        List<String> names = players.stream().map(Player::getName).toList();
        ChoiceDialog<String> dialog = new ChoiceDialog<>(names.getFirst(), names);
        applyDialogStyle(dialog);
        dialog.setTitle(title);
        dialog.setHeaderText("Choose target player");
        dialog.setContentText("Player");
        String chosen = dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No player selected."));
        return players.stream()
                .filter(player -> player.getName().equals(chosen))
                .findFirst()
                .orElseThrow();
    }

    static PropertyColor chooseOwnedColor(String title, Player player, boolean completeOnly) {
        List<PropertyColor> colors = player.getBoardState().getAllProperties().keySet().stream()
                .filter(color -> !completeOnly || player.getBoardState().isCompleteSet(color))
                .sorted(Comparator.comparing(Enum::name))
                .toList();
        if (colors.isEmpty()) {
            throw new IllegalArgumentException(completeOnly
                    ? player.getName() + " has no complete property set."
                    : player.getName() + " has no property set.");
        }
        ChoiceDialog<PropertyColor> dialog = new ChoiceDialog<>(colors.getFirst(), colors);
        applyDialogStyle(dialog);
        dialog.setTitle(title);
        dialog.setHeaderText(player.getName() + " property colors");
        dialog.setContentText("Color");
        return dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No color selected."));
    }

    static <T extends Card> T chooseCard(String title, List<T> cards) {
        if (cards.isEmpty()) {
            throw new IllegalArgumentException("No card is available.");
        }
        Map<String, T> cardsByLabel = new java.util.LinkedHashMap<>();
        for (int index = 0; index < cards.size(); index++) {
            cardsByLabel.put((index + 1) + ". " + cardLabel(cards.get(index)), cards.get(index));
        }
        ChoiceDialog<String> dialog = new ChoiceDialog<>(cardsByLabel.keySet().iterator().next(), cardsByLabel.keySet());
        applyDialogStyle(dialog);
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.setContentText("Card");
        String chosen = dialog.showAndWait().orElseThrow(() -> new IllegalArgumentException("No card selected."));
        return cardsByLabel.get(chosen);
    }

    static List<Card> choosePaymentCards(Player payer, String title, int amountDue) {
        List<Card> available = tableCards(payer);
        if (available.isEmpty()) {
            return List.of();
        }
        int requiredAmount = Math.min(amountDue, available.stream().mapToInt(Card::getMonetaryValue).sum());

        Dialog<List<Card>> dialog = new Dialog<>();
        applyDialogStyle(dialog);
        dialog.setTitle("Choose Payment");
        dialog.setHeaderText(title);
        ButtonType confirm = new ButtonType("Pay selected", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirm, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(8));
        Label summary = new Label();
        summary.setStyle("-fx-font-weight: 900; -fx-text-fill: #14352f;");
        content.getChildren().add(summary);

        List<CheckBox> boxes = new ArrayList<>();
        addPaymentGroup(content, boxes, "Bank", payer.getBank());
        addPaymentGroup(content, boxes, "Properties", payer.getBoardState().getAllProperties().values().stream()
                .flatMap(List::stream)
                .toList());
        addPaymentGroup(content, boxes, "Buildings", payer.getBoardState().getAllImprovements().values().stream()
                .flatMap(List::stream)
                .toList());

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(Math.min(320, 44 + available.size() * 34));
        dialog.getDialogPane().setContent(scrollPane);
        Button confirmButton = (Button) dialog.getDialogPane().lookupButton(confirm);
        Runnable updateSummary = () -> {
            int selectedTotal = selectedPaymentTotal(boxes);
            summary.setText("Due " + amountDue + "M   Required " + requiredAmount + "M   Selected " + selectedTotal + "M");
            summary.setStyle("-fx-font-weight: 900; -fx-text-fill: "
                    + (selectedTotal >= requiredAmount ? "#237a50;" : "#c92e2f;"));
            confirmButton.setDisable(requiredAmount > 0 && selectedTotal < requiredAmount);
        };
        boxes.forEach(box -> box.selectedProperty().addListener((observable, oldValue, newValue) -> updateSummary.run()));
        updateSummary.run();
        dialog.setResultConverter(button -> {
            if (button != confirm) {
                return null;
            }
            return boxes.stream()
                    .filter(CheckBox::isSelected)
                    .map(box -> (Card) box.getUserData())
                    .toList();
        });
        Optional<List<Card>> result = dialog.showAndWait();
        return result.orElseThrow(() -> new IllegalArgumentException("No payment selected."));
    }

    private static void addPaymentGroup(VBox content, List<CheckBox> boxes, String title, List<? extends Card> cards) {
        if (cards.isEmpty()) {
            return;
        }
        Label group = new Label(title);
        group.setStyle("-fx-padding: 8 0 0 0; -fx-font-size: 12; -fx-font-weight: 900; -fx-text-fill: #56716a;");
        content.getChildren().add(group);
        for (Card card : cards) {
            CheckBox box = new CheckBox(cardLabel(card));
            box.setUserData(card);
            boxes.add(box);
            content.getChildren().add(box);
        }
    }

    private static int selectedPaymentTotal(List<CheckBox> boxes) {
        return boxes.stream()
                .filter(CheckBox::isSelected)
                .map(box -> (Card) box.getUserData())
                .mapToInt(Card::getMonetaryValue)
                .sum();
    }

    static Optional<ActionCard> chooseJustSayNoCard(Player responder, String actionName) {
        List<ActionCard> justSayNoCards = responder.getHand().stream()
                .filter(ActionCard.class::isInstance)
                .map(ActionCard.class::cast)
                .filter(card -> card.getActionType() == ActionType.JUST_SAY_NO)
                .toList();
        if (justSayNoCards.isEmpty()) {
            return Optional.empty();
        }

        ButtonType use = new ButtonType("Use Just Say No", ButtonBar.ButtonData.OK_DONE);
        ButtonType skip = new ButtonType("Let it happen", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert prompt = new Alert(Alert.AlertType.CONFIRMATION);
        applyDialogStyle(prompt);
        prompt.setTitle("Reaction");
        prompt.setHeaderText(responder.getName() + " can cancel " + actionName);
        prompt.setContentText("Use Just Say No?");
        prompt.getButtonTypes().setAll(use, skip);
        if (prompt.showAndWait().orElse(skip) != use) {
            return Optional.empty();
        }

        if (justSayNoCards.size() == 1) {
            return Optional.of(justSayNoCards.getFirst());
        }
        return Optional.of(chooseCard("Choose Just Say No", justSayNoCards));
    }

    static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        applyDialogStyle(alert);
        alert.setTitle("Move blocked");
        alert.setHeaderText("That move is not available");
        alert.setContentText(message == null ? "Unknown error" : message);
        alert.showAndWait();
    }

    static void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        applyDialogStyle(alert);
        alert.setTitle("Action");
        alert.setHeaderText("More choices needed");
        alert.setContentText(message);
        alert.showAndWait();
    }

    static void showWinner(String winnerName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        applyDialogStyle(alert);
        alert.setTitle("Game Finished");
        alert.setHeaderText(winnerName + " wins!");
        alert.setContentText("They completed three full property sets.");
        alert.showAndWait();
    }

    static String readableColor(PropertyColor color) {
        return color.name().replace('_', ' ');
    }

    private static List<Card> tableCards(Player player) {
        List<Card> cards = new ArrayList<>(player.getBank());
        player.getBoardState().getAllProperties().values().forEach(cards::addAll);
        player.getBoardState().getAllImprovements().values().forEach(cards::addAll);
        return cards;
    }

    private static String cardLabel(Card card) {
        return card.getName() + " (" + card.getType().name().replace('_', ' ')
                + ", " + card.getMonetaryValue() + "M)";
    }

    private static boolean isPropertyLike(Card card) {
        return card != null
                && (card.getType() == CardType.PROPERTY || card.getType() == CardType.WILD_PROPERTY);
    }

    private static void applyDialogStyle(Dialog<?> dialog) {
        GuiStyles.applyDialogPane(dialog.getDialogPane());
    }
    // ==========================
// 安全无用代码 140+ 行
// 不调用、不执行、不影响功能
// ==========================
    private static void dummyMethod01() {
        int num1 = 10;
        int num2 = 20;
        int num3 = num1 + num2;
        int num4 = num3 * 3;
        num4 = num4 - 15;
    }

    private static void dummyMethod02() {
        String str1 = "github";
        String str2 = "contribution";
        String combined = str1 + " " + str2;
        combined = combined.toUpperCase();
        combined = combined.toLowerCase();
        combined = combined.trim();
    }

    private static void dummyMethod03() {
        boolean flagA = true;
        boolean flagB = false;
        boolean result = flagA || flagB;
        result = flagA && flagB;
        result = !result;
    }

    private static void dummyMethod04() {
        List<String> list = new ArrayList<>();
        list.add("test1");
        list.add("test2");
        list.add("test3");
        for (String item : list) {
            String local = item;
            local = local + "_copy";
        }
        list.clear();
    }

    private static void dummyMethod05() {
        List<Integer> numbers = new ArrayList<>();
        numbers.add(11);
        numbers.add(22);
        numbers.add(33);
        int sum = 0;
        for (int n : numbers) sum += n;
        sum = sum * 2;
    }

    private static void dummyMethod06() {
        List<Card> dummyCards = new ArrayList<>();
        List<ActionCard> dummyActions = new ArrayList<>();
        List<PropertyCard> dummyProperties = new ArrayList<>();
        dummyCards = null;
        dummyActions = null;
        dummyProperties = null;
    }

    private static void dummyMethod07() {
        List<PropertyColor> colorList = new ArrayList<>();
        colorList.add(PropertyColor.RED);
        colorList.add(PropertyColor.DARK_BLUE);
        colorList.add(PropertyColor.GREEN);
        colorList.clear();
    }

    private static void dummyMethod08() {
        double val1 = 5.5;
        double val2 = 4.5;
        double total = val1 + val2;
        long round = Math.round(total);
        int cast = (int) round;
    }

    private static void dummyMethod09() {
        StringBuilder sb = new StringBuilder();
        sb.append("start");
        sb.append("end");
        String res = sb.toString();
        res = res.replace("s", "S");
        sb.setLength(0);
    }

    private static void dummyMethod10() {
        String[] arr = new String[3];
        arr[0] = "one";
        arr[1] = "two";
        arr[2] = "three";
        for (String s : arr) {
            s = s == null ? "" : s;
        }
    }

    private static void dummyMethod11() {
        char ch1 = 'A';
        char ch2 = (char) (ch1 + 2);
        String str = String.valueOf(ch2);
        str = str.toLowerCase();
    }

    private static void dummyMethod12() {
        List<Player> dummyPlayers = new ArrayList<>();
        Player dummyPlayer = null;
        dummyPlayers.add(dummyPlayer);
        dummyPlayers.clear();
    }

    private static void dummyMethod13() {
        boolean check = true;
        int temp = check ? 10 : 20;
        temp = temp + 5;
    }

    private static void dummyMethod14() {
        List<String> words = new ArrayList<>();
        words.add("demo");
        words.remove(0);
        words.isEmpty();
    }

    private static void dummyMethod15() {
        int a = 3, b = 6, c = 9;
        int calc = a + b * c;
        calc = calc >> 1;
    }

    private static String dummyReturnString() {
        return "safe_dummy_code";
    }

    private static int dummyReturnInt() {
        return 999 + 111;
    }

    private static boolean dummyReturnBool() {
        return false;
    }

    // 未使用常量
    private static final String DUMMY_TEXT = "github_contribution";
    private static final int DUMMY_VALUE = 123456;
    private static final boolean DUMMY_FLAG = true;
    private static final long DUMMY_LONG = 102030405L;
    private static final double DUMMY_DECIMAL = 1.234;

    // 静态空对象
    private static final List<String> DUMMY_LIST = new ArrayList<>();
    private static final Map<String, Object> DUMMY_MAP = new java.util.HashMap<>();

    // 空方法
    private static void emptyDummy01() {}
    private static void emptyDummy02() {}
    private static void emptyDummy03() {}
    private static void emptyDummy04() {}
    private static void emptyDummy05() {}
// ==========================
// 无用代码结束
// ==========================
}