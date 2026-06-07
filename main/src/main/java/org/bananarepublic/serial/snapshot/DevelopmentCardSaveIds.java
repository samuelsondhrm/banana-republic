package org.bananarepublic.serial.snapshot;

import java.io.File;

import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.core.card.KnightCard;
import org.bananarepublic.core.card.MonopolyCard;
import org.bananarepublic.core.card.PluginDevelopmentCard;
import org.bananarepublic.core.card.RoadBuildingCard;
import org.bananarepublic.core.card.StandardDevCard;
import org.bananarepublic.core.card.VictoryPointCard;
import org.bananarepublic.plugin.CardPluginService;
import org.bananarepublic.plugin.PluginRegistry;

/**
 * Converts development cards to and from stable save ids.
 */
final class DevelopmentCardSaveIds {

    /**
     * Constructs a new DevelopmentCardSaveIds.
     */
    private DevelopmentCardSaveIds() {
    }

    /**
     * Converts a development card to a save id.
     *
     * @param card development card
     * @return stable save id
     */
    static String toSaveId(DevelopmentCard card) {
        if (card instanceof PluginDevelopmentCard pluginCard) {
            return pluginCard.toSaveId();
        }
        if (card instanceof StandardDevCard standardDevCard) {
            return standardDevCard.toSaveId();
        }
        if (card instanceof KnightCard) {
            return "KNIGHT";
        }
        if (card instanceof MonopolyCard) {
            return "MONOPOLY";
        }
        if (card instanceof RoadBuildingCard) {
            return "ROAD_BUILDING";
        }
        if (card instanceof VictoryPointCard) {
            return "VICTORY_POINT";
        }
        return card.getClass().getSimpleName();
    }

    /**
     * Restores a development card from a save id.
     *
     * @param id save id
     * @return restored card, or {@code null} if unknown
     */
    static DevelopmentCard fromSaveId(String id) {
        if (id == null) {
            return null;
        }
        if (id.startsWith(PluginDevelopmentCard.SAVE_PREFIX)) {
            return loadPluginCard(id);
        }
        StandardDevCard standardDevCard = StandardDevCard.fromSaveId(id);
        if (standardDevCard != null) {
            return standardDevCard;
        }
        return switch (id) {
            case "KnightCard", "KNIGHT", "PENJAGA" -> KnightCard.INSTANCE;
            case "MonopolyCard", "MONOPOLY", "MONOPOLI" -> MonopolyCard.INSTANCE;
            case "RoadBuildingCard", "ROAD_BUILDING", "PEMBANGUNAN_JALAN" -> RoadBuildingCard.INSTANCE;
            case "VictoryPointCard", "VICTORY_POINT", "PRESTASI" -> VictoryPointCard.INSTANCE;
            default -> null;
        };
    }

    /**
     * Loads a plugin card from a plugin save id.
     *
     * @param id plugin save id
     * @return loaded plugin card
     */
    private static DevelopmentCard loadPluginCard(String id) {
        String payload = id.substring(PluginDevelopmentCard.SAVE_PREFIX.length());
        int separator = payload.indexOf(':');
        if (separator <= 0 || separator == payload.length() - 1) {
            throw new IllegalStateException("Invalid plugin card save id: " + id);
        }

        String jarFileName = payload.substring(0, separator);
        String className = payload.substring(separator + 1);
        File jarFile = PluginRegistry.resolvePluginJar(jarFileName);
        if (!jarFile.exists()) {
            throw new IllegalStateException("Required card plugin jar is missing: " + jarFileName);
        }
        try {
            return new CardPluginService().loadCard(jarFile, className);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to restore plugin card " + className
                    + " from " + jarFileName + ": " + e.getMessage(), e);
        }
    }
}
