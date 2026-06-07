package org.bananarepublic.serial.save;

/**
 * Normalizes legacy save id strings to the current board id format.
 */
public final class SaveIdNormalizer {

    private SaveIdNormalizer() {
    }

    public static String vertexId(String id) {
        if (id == null) {
            return null;
        }
        return id
                .replace(",TOP", ",NORTH")
                .replace(",BOTTOM", ",SOUTH")
                .replace(",TOP_LEFT", ",NORTH")
                .replace(",TOP_RIGHT", ",NORTH")
                .replace(",BOTTOM_LEFT", ",SOUTH")
                .replace(",BOTTOM_RIGHT", ",SOUTH");
    }

    public static String edgeId(String id) {
        if (id == null) {
            return null;
        }
        return id
                .replace(",TOP_LEFT", ",NORTH_WEST")
                .replace(",TOP_RIGHT", ",NORTH_WEST")
                .replace(",LEFT", ",WEST")
                .replace(",RIGHT", ",WEST")
                .replace(",BOTTOM_LEFT", ",SOUTH_WEST")
                .replace(",BOTTOM_RIGHT", ",SOUTH_WEST");
    }

    public static String tileTerrain(String name) {
        if (name == null) {
            return null;
        }
        return switch (name) {
            case "HUTAN" -> "FOREST";
            case "BUKIT" -> "HILL";
            case "LADANG" -> "FIELD";
            case "GUNUNG" -> "MOUNTAIN";
            case "KEBUN_PISANG" -> "GARDEN";
            case "GURUN" -> "DESERT";
            default -> name;
        };
    }

    public static String resourceType(String name) {
        if (name == null) {
            return null;
        }
        return switch (name) {
            case "KAYU" -> "WOOD";
            case "BATU_BATA" -> "BRICK";
            case "GANDUM" -> "GRAIN";
            case "BIJIH" -> "ORE";
            case "PISANG" -> "BANANA";
            default -> name;
        };
    }

    public static String structureType(String name) {
        if (name == null) {
            return null;
        }
        return switch (name) {
            case "POS_PANTAU" -> "WATCH_TOWER";
            case "LABORATORIUM" -> "LABORATORY";
            default -> name;
        };
    }
}
