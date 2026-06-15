package org.bananarepublic.ui.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.core.card.KnightCard;
import org.bananarepublic.core.card.MonopolyCard;
import org.bananarepublic.core.card.PluginDevelopmentCard;
import org.bananarepublic.core.card.RoadBuildingCard;
import org.bananarepublic.core.card.VictoryPointCard;

/**
 * CardUIHelper represents the Card ui helper class.
 */
public final class CardUIHelper {

    /**
     * Constructs a new CardUIHelper.
     */
    private CardUIHelper() {
    } // utility class, no instantiation

    /**
     * Gets the card image path.
     *
     * @param type the type
     * @return the get card image path value
     */
    public static String getCardImagePath(ResourceType type) {
        switch (type) {
            case WOOD:
                return "/assets/wood-card.png";
            case BRICK:
                return "/assets/brick-card.png";
            case GRAIN:
                return "/assets/wheat-card.png";
            case ORE:
                return "/assets/ore-card.png";
            case BANANA:
                return "/assets/banana-card.png";
            default:
                return "";
        }
    }

    /**
     * Build card stack.
     *
     * @param type  the type
     * @param count the count
     * @param cardW the card w
     * @param cardH the card h
     * @return the build card stack value
     */
    public static StackPane buildCardStack(ResourceType type, int count,
            double cardW, double cardH) {
        StackPane stack = new StackPane();
        stack.setAlignment(Pos.CENTER_LEFT);
        int visual = Math.min(count, 4);
        double step = 6.0;
        try {
            Image img = new Image(CardUIHelper.class.getResourceAsStream(getCardImagePath(type)));
            for (int i = 0; i < visual; i++) {
                ImageView iv = new ImageView(img);
                iv.setFitWidth(cardW);
                iv.setFitHeight(cardH);
                iv.setPreserveRatio(false);
                StackPane.setMargin(iv, new Insets(0, (visual - 1 - i) * step, 0, i * step));
                stack.getChildren().add(iv);
            }
        } catch (Exception ignored) {
        }

        if (count > 1) {
            Label badge = new Label(String.valueOf(count));
            badge.setStyle("-fx-background-color:#2962bd;-fx-text-fill:white;" +
                    "-fx-font-family:'Cinzel Bold','Cinzel';-fx-font-size:10px;" +
                    "-fx-background-radius:10;-fx-min-width:18px;-fx-min-height:18px;" +
                    "-fx-max-width:18px;-fx-max-height:18px;-fx-alignment:center;");
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new Insets(-5, -5, 0, 0));
            stack.getChildren().add(badge);
        }
        return stack;
    }


    public static String getDevCardImagePath(DevelopmentCard card) {
        if (card instanceof KnightCard) {
            return "/assets/knight-card.png";
        }
        if (card instanceof MonopolyCard) {
            return "/assets/monopoly-card.png";
        }
        if (card instanceof RoadBuildingCard) {
            return "/assets/road-building-card.png";
        }
        if (card instanceof VictoryPointCard) {
            return "/assets/secret-VP-card.png";
        }
        if (card instanceof PluginDevelopmentCard) {
            return "/assets/template-plugin-card.png";
        }
        return "/assets/devcard-icon.png";
    }

    /**
     * Gets the color name.
     *
     * @param colorHex the color hex
     * @return the get color name value
     */
    public static String getColorName(String colorHex) {
        if (colorHex == null) {
            return "red";
        }
        java.util.Map<String, String> map = java.util.Map.of(
                "#C0392B", "red", "#c0392b", "red",
                "#2980B9", "blue", "#2980b9", "blue",
                "#E67E22", "orange", "#e67e22", "orange",
                "#27AE60", "green", "#27ae60", "green");
        return map.getOrDefault(colorHex, "red"); // fallback to red
    }
}
