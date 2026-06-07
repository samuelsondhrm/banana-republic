package org.bananarepublic.serial.json;

import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.serial.snapshot.GameSnapshot;

import java.util.Map;

/**
 * Serializes {@link GameSnapshot} records to JSON (save format v1).
 */
public final class GameSnapshotJsonWriter {

    /**
     * Constructs a new GameSnapshotJsonWriter.
     */
    private GameSnapshotJsonWriter() {
    }

    /**
     * Writes a snapshot as pretty-printed JSON.
     *
     * @param snapshot game state to persist
     * @return UTF-8 JSON text
     */
    public static String toJson(GameSnapshot snapshot) {
        StringBuilder sb = new StringBuilder(4096);
        sb.append("{\n");
        appendField(sb, "version", snapshot.version(), 0);
        sb.append(",\n");
        appendStringField(sb, "timestamp", snapshot.timestamp(), 0);
        sb.append(",\n");
        appendMapConfig(sb, snapshot.mapConfig(), 0);
        sb.append(",\n");
        appendPlayers(sb, snapshot.players(), 0);
        sb.append(",\n");
        appendPlacements(sb, snapshot.placements(), 0);
        sb.append(",\n");
        appendSpecialAwards(sb, snapshot.specialAwards(), 0);
        sb.append(",\n");
        appendTurn(sb, snapshot.turn(), 0);
        sb.append(",\n");
        appendResourceMap(sb, "bank", snapshot.bank(), 0);
        sb.append(",\n");
        appendStringIntMap(sb, "deckRemaining", snapshot.deckRemaining(), 0);
        if (snapshot.meta() != null) {
            sb.append(",\n");
            appendMeta(sb, snapshot.meta(), 0);
        }
        sb.append("\n}\n");
        return sb.toString();
    }

    /**
     * Append map config.
     *
     * @param sb     the sb
     * @param map    the map
     * @param indent the indent
     */
    private static void appendMapConfig(StringBuilder sb, GameSnapshot.MapConfig map, int indent) {
        indent(sb, indent).append("\"mapConfig\": {\n");
        indent(sb, indent + 1).append("\"tiles\": [\n");
        for (int i = 0; i < map.tiles().size(); i++) {
            GameSnapshot.Tile tile = map.tiles().get(i);
            indent(sb, indent + 2).append("{ ");
            appendStringInline(sb, "key", tile.key());
            sb.append(", ");
            appendStringInline(sb, "terrain", tile.terrain().name());
            sb.append(", ");
            appendFieldInline(sb, "number", tile.number());
            sb.append(" }");
            if (i < map.tiles().size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        indent(sb, indent + 1).append("],\n");
        indent(sb, indent + 1).append("\"robberTileKey\": ");
        appendJsonString(sb, map.robberTileKey());
        sb.append(",\n");
        indent(sb, indent + 1).append("\"harbors\": [\n");
        for (int i = 0; i < map.harbors().size(); i++) {
            GameSnapshot.HarborConfig harbor = map.harbors().get(i);
            indent(sb, indent + 2).append("{ ");
            appendStringInline(sb, "type", harbor.type().name());
            sb.append(", ");
            appendStringInline(sb, "vertexId0", harbor.vertexId0());
            sb.append(", ");
            appendStringInline(sb, "vertexId1", harbor.vertexId1());
            sb.append(" }");
            if (i < map.harbors().size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        indent(sb, indent + 1).append("]\n");
        indent(sb, indent).append("}");
    }

    /**
     * Append players.
     *
     * @param sb      the sb
     * @param players the players
     * @param indent  the indent
     */
    private static void appendPlayers(StringBuilder sb, java.util.List<GameSnapshot.Player> players, int indent) {
        indent(sb, indent).append("\"players\": [\n");
        for (int i = 0; i < players.size(); i++) {
            GameSnapshot.Player p = players.get(i);
            indent(sb, indent + 1).append("{\n");
            appendField(sb, "id", p.id(), indent + 2);
            sb.append(",\n");
            appendStringField(sb, "name", p.name(), indent + 2);
            sb.append(",\n");
            appendStringField(sb, "colorId", p.colorId(), indent + 2);
            sb.append(",\n");
            appendResourceMap(sb, "resources", p.resources(), indent + 2);
            sb.append(",\n");
            appendStringIntMap(sb, "devCardsInHand", p.devCardsInHand(), indent + 2);
            sb.append(",\n");
            appendField(sb, "roadsLeft", p.roadsLeft(), indent + 2);
            sb.append(",\n");
            appendField(sb, "postsLeft", p.postsLeft(), indent + 2);
            sb.append(",\n");
            appendField(sb, "labsLeft", p.labsLeft(), indent + 2);
            sb.append(",\n");
            appendField(sb, "playedKnights", p.playedKnights(), indent + 2);
            sb.append(",\n");
            appendField(sb, "victoryPoints", p.victoryPoints(), indent + 2);
            sb.append(",\n");
            appendBooleanField(sb, "isActive", p.isActive(), indent + 2);
            sb.append("\n");
            indent(sb, indent + 1).append("}");
            if (i < players.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        indent(sb, indent).append("]");
    }

    /**
     * Append placements.
     *
     * @param sb         the sb
     * @param placements the placements
     * @param indent     the indent
     */
    private static void appendPlacements(StringBuilder sb, GameSnapshot.Placements placements, int indent) {
        indent(sb, indent).append("\"placements\": {\n");
        indent(sb, indent + 1).append("\"structures\": [\n");
        for (int i = 0; i < placements.structures().size(); i++) {
            GameSnapshot.Structure s = placements.structures().get(i);
            indent(sb, indent + 2).append("{ ");
            appendStringInline(sb, "vertexId", s.vertexId());
            sb.append(", ");
            appendFieldInline(sb, "ownerId", s.ownerId());
            sb.append(", ");
            appendStringInline(sb, "type", s.type().name());
            sb.append(" }");
            if (i < placements.structures().size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        indent(sb, indent + 1).append("],\n");
        indent(sb, indent + 1).append("\"roads\": [\n");
        for (int i = 0; i < placements.roads().size(); i++) {
            GameSnapshot.Road r = placements.roads().get(i);
            indent(sb, indent + 2).append("{ ");
            appendStringInline(sb, "edgeId", r.edgeId());
            sb.append(", ");
            appendFieldInline(sb, "ownerId", r.ownerId());
            sb.append(" }");
            if (i < placements.roads().size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        indent(sb, indent + 1).append("]\n");
        indent(sb, indent).append("}");
    }

    /**
     * Append special awards.
     *
     * @param sb     the sb
     * @param awards the awards
     * @param indent the indent
     */
    private static void appendSpecialAwards(StringBuilder sb, GameSnapshot.SpecialAwards awards, int indent) {
        indent(sb, indent).append("\"specialAwards\": {\n");
        indent(sb, indent + 1).append("\"longestRoadHolderId\": ");
        appendNullableInt(sb, awards.longestRoadHolderId());
        sb.append(",\n");
        indent(sb, indent + 1).append("\"largestArmyHolderId\": ");
        appendNullableInt(sb, awards.largestArmyHolderId());
        sb.append("\n");
        indent(sb, indent).append("}");
    }

    /**
     * Append turn.
     *
     * @param sb     the sb
     * @param turn   the turn
     * @param indent the indent
     */
    private static void appendTurn(StringBuilder sb, GameSnapshot.Turn turn, int indent) {
        indent(sb, indent).append("\"turn\": {\n");
        appendField(sb, "currentPlayerIndex", turn.currentPlayerIndex(), indent + 1);
        sb.append(",\n");
        indent(sb, indent + 1).append("\"phase\": ");
        appendJsonString(sb, turn.phase().name());
        sb.append(",\n");
        appendField(sb, "timerSecondsLeft", turn.timerSecondsLeft(), indent + 1);
        sb.append(",\n");
        indent(sb, indent + 1).append("\"lastDice\": { ");
        appendFieldInline(sb, "d1", turn.lastDice().d1());
        sb.append(", ");
        appendFieldInline(sb, "d2", turn.lastDice().d2());
        sb.append(" },\n");
        appendBooleanField(sb, "devCardBoughtThisTurn", turn.devCardBoughtThisTurn(), indent + 1);
        sb.append(",\n");
        appendBooleanField(sb, "robberPhaseComplete", turn.robberPhaseComplete(), indent + 1);
        sb.append("\n");
        indent(sb, indent).append("}");
    }

    /**
     * Append meta.
     *
     * @param sb     the sb
     * @param meta   the meta
     * @param indent the indent
     */
    private static void appendMeta(StringBuilder sb, GameSnapshot.Meta meta, int indent) {
        indent(sb, indent).append("\"meta\": {\n");
        appendStringField(sb, "mapGeneratorId", meta.mapGeneratorId(), indent + 1);
        sb.append(",\n");
        appendStringField(sb, "savePolicy", meta.savePolicy(), indent + 1);
        sb.append("\n");
        indent(sb, indent).append("}");
    }

    /**
     * Append resource map.
     *
     * @param sb     the sb
     * @param name   the name
     * @param map    the map
     * @param indent the indent
     */
    private static void appendResourceMap(StringBuilder sb, String name, Map<ResourceType, Integer> map, int indent) {
        indent(sb, indent).append("\"").append(name).append("\": {\n");
        ResourceType[] types = ResourceType.values();
        for (int i = 0; i < types.length; i++) {
            ResourceType type = types[i];
            indent(sb, indent + 1).append("\"").append(type.name()).append("\": ")
                    .append(map.getOrDefault(type, 0));
            if (i < types.length - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        indent(sb, indent).append("}");
    }

    /**
     * Append string int map.
     *
     * @param sb     the sb
     * @param name   the name
     * @param map    the map
     * @param indent the indent
     */
    private static void appendStringIntMap(StringBuilder sb, String name, Map<String, Integer> map, int indent) {
        indent(sb, indent).append("\"").append(name).append("\": {\n");
        int i = 0;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            indent(sb, indent + 1).append("\"").append(escape(entry.getKey())).append("\": ")
                    .append(entry.getValue());
            if (i < map.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
            i++;
        }
        indent(sb, indent).append("}");
    }

    /**
     * Append field.
     *
     * @param sb     the sb
     * @param name   the name
     * @param value  the value
     * @param indent the indent
     */
    private static void appendField(StringBuilder sb, String name, int value, int indent) {
        indent(sb, indent).append("\"").append(name).append("\": ").append(value);
    }

    /**
     * Append field inline.
     *
     * @param sb    the sb
     * @param name  the name
     * @param value the value
     */
    private static void appendFieldInline(StringBuilder sb, String name, int value) {
        sb.append("\"").append(name).append("\": ").append(value);
    }

    /**
     * Append string field.
     *
     * @param sb     the sb
     * @param name   the name
     * @param value  the value
     * @param indent the indent
     */
    private static void appendStringField(StringBuilder sb, String name, String value, int indent) {
        indent(sb, indent).append("\"").append(name).append("\": ");
        appendJsonString(sb, value);
    }

    /**
     * Append string inline.
     *
     * @param sb    the sb
     * @param name  the name
     * @param value the value
     */
    private static void appendStringInline(StringBuilder sb, String name, String value) {
        sb.append("\"").append(name).append("\": ");
        appendJsonString(sb, value);
    }

    /**
     * Append boolean field.
     *
     * @param sb     the sb
     * @param name   the name
     * @param value  the value
     * @param indent the indent
     */
    private static void appendBooleanField(StringBuilder sb, String name, boolean value, int indent) {
        indent(sb, indent).append("\"").append(name).append("\": ").append(value);
    }

    /**
     * Append nullable int.
     *
     * @param sb    the sb
     * @param value the value
     */
    private static void appendNullableInt(StringBuilder sb, Integer value) {
        if (value == null) {
            sb.append("null");
        } else {
            sb.append(value);
        }
    }

    /**
     * Append json string.
     *
     * @param sb    the sb
     * @param value the value
     */
    private static void appendJsonString(StringBuilder sb, String value) {
        sb.append("\"").append(escape(value)).append("\"");
    }

    /**
     * Escape.
     *
     * @param value the value
     * @return the escape value
     */
    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * Indent.
     *
     * @param sb    the sb
     * @param level the level
     * @return the indent value
     */
    private static StringBuilder indent(StringBuilder sb, int level) {
        sb.append("  ".repeat(Math.max(0, level)));
        return sb;
    }
}
