package org.bananarepublic.serial.json;

import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.serial.save.SaveIdNormalizer;
import org.bananarepublic.serial.snapshot.GameSnapshot;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Maps JSON save files to {@link GameSnapshot} records (load-only).
 * <p>
 * Uses an embedded {@link SimpleJsonParser} so no Gson/Jackson dependency is
 * required.
 * Package-private parse helpers validate types and enum names against the core
 * domain.
 * </p>
 */
public final class GameSnapshotJsonMapper {

    /**
     * Utility class; use static methods only.
     */
    private GameSnapshotJsonMapper() {
    }

    /**
     * Serializes a snapshot to JSON.
     *
     * @param snapshot game state to write
     * @return JSON text
     */
    public static String toJson(GameSnapshot snapshot) {
        return GameSnapshotJsonWriter.toJson(snapshot);
    }

    /**
     * Parses a complete save file JSON document into a {@link GameSnapshot}.
     *
     * @param json UTF-8 JSON text (see {@code saves/example-game-v1.json})
     * @return immutable snapshot ready for {@code Game.restore}
     * @throws GameSnapshotLoader.SaveLoadException if JSON is malformed or required
     *                                              fields are missing/invalid
     */
    public static GameSnapshot fromJson(String json) throws GameSnapshotLoader.SaveLoadException {
        try {
            Object root = SimpleJsonParser.parse(json);
            return fromRootMap(asMap(root, "root"));
        } catch (JsonParseException e) {
            throw new GameSnapshotLoader.SaveLoadException("Invalid JSON: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new GameSnapshotLoader.SaveLoadException(e.getMessage(), e);
        }
    }

    /**
     * Builds the root snapshot from the top-level JSON object.
     *
     * @param root parsed JSON object for the save file
     * @return assembled {@link GameSnapshot}
     * @throws IllegalArgumentException if {@code version} is unsupported or a
     *                                  required field is invalid
     */
    private static GameSnapshot fromRootMap(Map<String, Object> root) {
        int version = asInt(root.get("version"), "version");
        if (version < 1 || version > GameSnapshot.CURRENT_FORMAT_VERSION) {
            throw new IllegalArgumentException(
                    "Unsupported save version " + version + " (supported: 1.." + GameSnapshot.CURRENT_FORMAT_VERSION
                            + ")");
        }

        String timestamp = asString(root.get("timestamp"), "timestamp");
        GameSnapshot.MapConfig mapConfig = parseMapConfig(asMap(root.get("mapConfig"), "mapConfig"));
        List<GameSnapshot.Player> players = parsePlayers(asList(root.get("players"), "players"));
        GameSnapshot.Placements placements = parsePlacements(asMap(root.get("placements"), "placements"));
        GameSnapshot.SpecialAwards specialAwards = parseSpecialAwards(
                asMap(root.get("specialAwards"), "specialAwards"));
        GameSnapshot.Turn turn = parseTurn(asMap(root.get("turn"), "turn"));
        Map<ResourceType, Integer> bank = parseResourceMap(asMap(root.get("bank"), "bank"));
        Map<String, Integer> deckRemaining = parseStringIntMap(asMap(root.get("deckRemaining"), "deckRemaining"));

        GameSnapshot.Meta meta = null;
        if (root.get("meta") != null) {
            meta = parseMeta(asMap(root.get("meta"), "meta"));
        }

        return new GameSnapshot(
                version,
                timestamp,
                mapConfig,
                players,
                placements,
                specialAwards,
                turn,
                bank,
                deckRemaining,
                meta);
    }

    /**
     * Parses the {@code mapConfig} object.
     *
     * @param map JSON object under {@code mapConfig}
     * @return map configuration snapshot
     */
    private static GameSnapshot.MapConfig parseMapConfig(Map<String, Object> map) {
        List<GameSnapshot.Tile> tiles = asList(map.get("tiles"), "mapConfig.tiles").stream()
                .map(obj -> {
                    Map<String, Object> tile = asMap(obj, "tile");
                    String terrainName = SaveIdNormalizer.tileTerrain(asString(tile.get("terrain"), "tile.terrain"));
                    return new GameSnapshot.Tile(
                            asString(tile.get("key"), "tile.key"),
                            enumValue(terrainName, org.bananarepublic.api.board.Tile.Type.class, "tile.terrain"),
                            asInt(tile.get("number"), "tile.number"));
                })
                .toList();

        String robberTileKey = asString(map.get("robberTileKey"), "mapConfig.robberTileKey");

        List<GameSnapshot.HarborConfig> harbors = List.of();
        if (map.get("harbors") != null) {
            harbors = asList(map.get("harbors"), "mapConfig.harbors").stream()
                    .map(obj -> {
                        Map<String, Object> harbor = asMap(obj, "harbor");
                        return new GameSnapshot.HarborConfig(
                                enumValue(
                                        harbor.get("type"),
                                        org.bananarepublic.api.domain.Harbor.Type.class,
                                        "harbor.type"),
                                asString(harbor.get("vertexId0"), "harbor.vertexId0"),
                                asString(harbor.get("vertexId1"), "harbor.vertexId1"));
                    })
                    .toList();
        }

        return new GameSnapshot.MapConfig(tiles, robberTileKey, harbors);
    }

    /**
     * Parses the {@code players} array.
     *
     * @param list JSON array of player objects
     * @return list of player snapshots
     */
    private static List<GameSnapshot.Player> parsePlayers(List<Object> list) {
        return list.stream().map(obj -> {
            Map<String, Object> player = asMap(obj, "player");
            return new GameSnapshot.Player(
                    asInt(player.get("id"), "player.id"),
                    asString(player.get("name"), "player.name"),
                    asString(player.get("colorId"), "player.colorId"),
                    parseResourceMap(asMap(player.get("resources"), "player.resources")),
                    parseDevCardMap(player.get("devCardsInHand")),
                    asInt(player.get("roadsLeft"), "player.roadsLeft"),
                    asInt(player.get("postsLeft"), "player.postsLeft"),
                    asInt(player.get("labsLeft"), "player.labsLeft"),
                    asInt(player.get("playedKnights"), "player.playedKnights"),
                    asInt(player.get("victoryPoints"), "player.victoryPoints"),
                    asBoolean(player.get("isActive"), "player.isActive"));
        }).toList();
    }

    /**
     * Parses the {@code placements} object (structures and roads).
     *
     * @param map JSON object under {@code placements}
     * @return board placements snapshot
     */
    private static GameSnapshot.Placements parsePlacements(Map<String, Object> map) {
        List<GameSnapshot.Structure> structures = List.of();
        if (map.get("structures") != null) {
            structures = asList(map.get("structures"), "placements.structures").stream()
                    .map(obj -> {
                        Map<String, Object> s = asMap(obj, "structure");
                        String typeName = SaveIdNormalizer.structureType(asString(s.get("type"), "structure.type"));
                        return new GameSnapshot.Structure(
                                asString(s.get("vertexId"), "structure.vertexId"),
                                asInt(s.get("ownerId"), "structure.ownerId"),
                                enumValue(typeName, org.bananarepublic.api.domain.Structure.Type.class,
                                        "structure.type"));
                    })
                    .toList();
        }

        List<GameSnapshot.Road> roads = List.of();
        if (map.get("roads") != null) {
            roads = asList(map.get("roads"), "placements.roads").stream()
                    .map(obj -> {
                        Map<String, Object> r = asMap(obj, "road");
                        return new GameSnapshot.Road(
                                asString(r.get("edgeId"), "road.edgeId"),
                                asInt(r.get("ownerId"), "road.ownerId"));
                    })
                    .toList();
        }

        return new GameSnapshot.Placements(structures, roads);
    }

    /**
     * Parses {@code specialAwards} (nullable holder ids).
     *
     * @param map JSON object under {@code specialAwards}
     * @return special awards snapshot
     */
    private static GameSnapshot.SpecialAwards parseSpecialAwards(Map<String, Object> map) {
        return new GameSnapshot.SpecialAwards(
                asNullableInt(map.get("longestRoadHolderId")),
                asNullableInt(map.get("largestArmyHolderId")));
    }

    /**
     * Parses {@code turn} state including nested {@code lastDice}.
     *
     * @param map JSON object under {@code turn}
     * @return turn snapshot
     */
    private static GameSnapshot.Turn parseTurn(Map<String, Object> map) {
        Map<String, Object> diceMap = asMap(map.get("lastDice"), "turn.lastDice");
        GameSnapshot.Dice dice = new GameSnapshot.Dice(
                asInt(diceMap.get("d1"), "turn.lastDice.d1"),
                asInt(diceMap.get("d2"), "turn.lastDice.d2"));

        return new GameSnapshot.Turn(
                asInt(map.get("currentPlayerIndex"), "turn.currentPlayerIndex"),
                enumValue(map.get("phase"), GameSnapshot.TurnPhase.class, "turn.phase"),
                asInt(map.get("timerSecondsLeft"), "turn.timerSecondsLeft"),
                dice,
                asBoolean(map.get("devCardBoughtThisTurn"), "turn.devCardBoughtThisTurn"),
                asBoolean(map.get("robberPhaseComplete"), "turn.robberPhaseComplete"));
    }

    /**
     * Parses optional {@code meta} object.
     *
     * @param map JSON object under {@code meta}
     * @return metadata snapshot
     */
    private static GameSnapshot.Meta parseMeta(Map<String, Object> map) {
        return new GameSnapshot.Meta(
                asString(map.get("mapGeneratorId"), "meta.mapGeneratorId"),
                asString(map.get("savePolicy"), "meta.savePolicy"));
    }

    /**
     * Converts a JSON object keyed by {@link ResourceType} name to an enum map.
     *
     * @param map JSON object of resource name to count
     * @return enum map of resource supplies or hand counts
     */
    private static Map<ResourceType, Integer> parseResourceMap(Map<String, Object> map) {
        Map<ResourceType, Integer> result = new EnumMap<>(ResourceType.class);
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = SaveIdNormalizer.resourceType(entry.getKey());
            ResourceType type = ResourceType.valueOf(key);
            result.put(type, asInt(entry.getValue(), "resource." + entry.getKey()));
        }
        return result;
    }

    /**
     * Parses development card counts keyed by save id string.
     */
    private static Map<String, Integer> parseDevCardMap(Object value) {
        if (value == null) {
            return Map.of();
        }
        Map<String, Object> map = asMap(value, "player.devCardsInHand");
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            result.put(entry.getKey(), asInt(entry.getValue(), "devCard." + entry.getKey()));
        }
        return result;
    }

    /**
     * Converts a JSON object with string keys and integer values (e.g.
     * {@code deckRemaining}).
     *
     * @param map JSON object of string to count
     * @return linked map preserving key order
     */
    private static Map<String, Integer> parseStringIntMap(Map<String, Object> map) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            result.put(entry.getKey(), asInt(entry.getValue(), "deck." + entry.getKey()));
        }
        return result;
    }

    /**
     * Casts a parsed JSON value to a string-keyed object map.
     *
     * @param value parsed JSON value
     * @param field field path for error messages (e.g. {@code "mapConfig"})
     * @return the value as a map
     * @throws IllegalArgumentException if {@code value} is null or not an object
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException("Missing object field: " + field);
        }
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException("Expected object at " + field);
        }
        return (Map<String, Object>) value;
    }

    /**
     * Casts a parsed JSON value to a list.
     *
     * @param value parsed JSON value
     * @param field field path for error messages
     * @return the value as a list
     * @throws IllegalArgumentException if {@code value} is null or not an array
     */
    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException("Missing array field: " + field);
        }
        if (!(value instanceof List)) {
            throw new IllegalArgumentException("Expected array at " + field);
        }
        return (List<Object>) value;
    }

    /**
     * Casts a parsed JSON value to a non-null string.
     *
     * @param value parsed JSON value
     * @param field field path for error messages
     * @return the string value
     * @throws IllegalArgumentException if {@code value} is null or not a string
     */
    private static String asString(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException("Missing string field: " + field);
        }
        if (!(value instanceof String)) {
            throw new IllegalArgumentException("Expected string at " + field);
        }
        return (String) value;
    }

    /**
     * Casts a parsed JSON value to an integer.
     *
     * @param value parsed JSON value (typically {@link Number})
     * @param field field path for error messages
     * @return int value
     * @throws IllegalArgumentException if {@code value} is null or not numeric
     */
    private static int asInt(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException("Missing number field: " + field);
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("Expected number at " + field);
    }

    /**
     * Casts a parsed JSON value to an integer or {@code null}.
     *
     * @param value parsed JSON value
     * @return integer or {@code null} for JSON {@code null}
     * @throws IllegalArgumentException if {@code value} is non-null but not numeric
     */
    private static Integer asNullableInt(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("Expected number or null");
    }

    /**
     * Casts a parsed JSON value to a boolean.
     *
     * @param value parsed JSON value
     * @param field field path for error messages
     * @return boolean value
     * @throws IllegalArgumentException if {@code value} is null or not a boolean
     */
    private static boolean asBoolean(Object value, String field) {
        if (value == null) {
            throw new IllegalArgumentException("Missing boolean field: " + field);
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        throw new IllegalArgumentException("Expected boolean at " + field);
    }

    /**
     * Parses an enum constant from its JSON string name.
     *
     * @param value parsed JSON value (string)
     * @param type  enum class
     * @param field field path for error messages
     * @param <E>   enum type
     * @return enum constant
     * @throws IllegalArgumentException if the name is unknown for {@code type}
     */
    private static <E extends Enum<E>> E enumValue(Object value, Class<E> type, String field) {
        if (value == null) {
            throw new IllegalArgumentException("Missing enum field: " + field);
        }
        if (!(value instanceof String name)) {
            throw new IllegalArgumentException("Expected enum string at " + field);
        }
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown " + type.getSimpleName() + " value at " + field + ": " + name);
        }
    }

    // ---------------------------------------------------------------------------
    // Minimal JSON parser (objects, arrays, strings, numbers, booleans, null)
    // ---------------------------------------------------------------------------

    /**
     * Unchecked exception for malformed JSON syntax (converted to
     * {@link GameSnapshotLoader.SaveLoadException}).
     */
    private static final class JsonParseException extends RuntimeException {

        /**
         * @param message error without index
         */
        JsonParseException(String message) {
            super(message);
        }

        /**
         * @param message error description
         * @param index   character index in the source string
         */
        JsonParseException(String message, int index) {
            super(message + " (at index " + index + ")");
        }
    }

    /**
     * Recursive-descent parser sufficient for save-file JSON (no third-party
     * library).
     */
    private static final class SimpleJsonParser {

        /**
         * The json.
         */
        private final String json;
        /**
         * The index.
         */
        private int index;

        /**
         * @param json source text
         */
        private SimpleJsonParser(String json) {
            this.json = json;
            this.index = 0;
        }

        /**
         * Parses a JSON document into nested {@link Map}, {@link List}, and scalar
         * types.
         *
         * @param json JSON text
         * @return root value (usually a {@link Map})
         * @throws JsonParseException if input is empty or syntactically invalid
         */
        static Object parse(String json) {
            if (json == null || json.isBlank()) {
                throw new JsonParseException("JSON is empty");
            }
            SimpleJsonParser parser = new SimpleJsonParser(json);
            Object value = parser.parseValue();
            parser.skipWhitespace();
            if (parser.index != json.length()) {
                throw new JsonParseException("Unexpected trailing content", parser.index);
            }
            return value;
        }

        /**
         * Dispatches on the next token to parse any JSON value.
         *
         * @return parsed value
         */
        private Object parseValue() {
            skipWhitespace();
            if (index >= json.length()) {
                throw new JsonParseException("Unexpected end of input", index);
            }
            char c = json.charAt(index);
            return switch (c) {
                case '{' -> parseObject();
                case '[' -> parseArray();
                case '"' -> parseString();
                case 't' -> parseLiteral("true", Boolean.TRUE);
                case 'f' -> parseLiteral("false", Boolean.FALSE);
                case 'n' -> parseLiteral("null", null);
                default -> {
                    if (c == '-' || Character.isDigit(c)) {

                        yield parseNumber();
                    }
                    throw new JsonParseException("Unexpected character '" + c + "'", index);

                }
            };
        }

        /**
         * Parses a JSON object into a {@link LinkedHashMap}.
         *
         * @return string-keyed map of parsed values
         */
        private Map<String, Object> parseObject() {
            expect('{');
            Map<String, Object> object = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                index++;
                return object;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                object.put(key, parseValue());
                skipWhitespace();
                if (peek('}')) {
                    index++;
                    return object;
                }
                expect(',');
            }
        }

        /**
         * Parses a JSON array into an {@link ArrayList}.
         *
         * @return list of parsed elements
         */
        private List<Object> parseArray() {
            expect('[');
            List<Object> array = new ArrayList<>();
            skipWhitespace();
            if (peek(']')) {
                index++;
                return array;
            }
            while (true) {
                array.add(parseValue());
                skipWhitespace();
                if (peek(']')) {
                    index++;
                    return array;
                }
                expect(',');
                skipWhitespace();
            }
        }

        /**
         * Parses a double-quoted JSON string (with basic escape support).
         *
         * @return decoded string content
         */
        private String parseString() {
            expect('"');
            StringBuilder builder = new StringBuilder();
            while (index < json.length()) {
                char c = json.charAt(index++);
                if (c == '"') {
                    return builder.toString();
                }
                if (c == '\\') {
                    if (index >= json.length()) {
                        throw new JsonParseException("Unterminated escape", index);
                    }
                    char esc = json.charAt(index++);
                    builder.append(switch (esc) {
                        case '"', '\\', '/' -> esc;
                        case 'b' -> '\b';
                        case 'f' -> '\f';
                        case 'n' -> '\n';
                        case 'r' -> '\r';
                        case 't' -> '\t';
                        case 'u' -> parseUnicodeEscape();
                        default -> throw new JsonParseException("Invalid escape \\" + esc, index);
                    });
                } else {
                    builder.append(c);
                }
            }
            throw new JsonParseException("Unterminated string", index);
        }

        /**
         * Parses a {@code \\uXXXX} escape sequence.
         *
         * @return decoded Unicode character
         */
        private char parseUnicodeEscape() {
            if (index + 4 > json.length()) {
                throw new JsonParseException("Invalid unicode escape", index);
            }
            int code = 0;
            for (int i = 0; i < 4; i++) {
                char hex = json.charAt(index++);
                int digit = Character.digit(hex, 16);
                if (digit < 0) {
                    throw new JsonParseException("Invalid unicode escape", index);
                }
                code = (code << 4) + digit;
            }
            return (char) code;
        }

        /**
         * Parses an integer or floating-point literal.
         *
         * @return {@link Integer}, {@link Long}, or {@link Double}
         */
        private Number parseNumber() {
            int start = index;
            if (peek('-')) {
                index++;
            }
            while (index < json.length() && Character.isDigit(json.charAt(index))) {
                index++;
            }
            boolean isDouble = false;
            if (index < json.length() && json.charAt(index) == '.') {
                isDouble = true;
                index++;
                while (index < json.length() && Character.isDigit(json.charAt(index))) {
                    index++;
                }
            }
            if (index < json.length() && (json.charAt(index) == 'e' || json.charAt(index) == 'E')) {
                isDouble = true;
                index++;
                if (index < json.length() && (json.charAt(index) == '+' || json.charAt(index) == '-')) {
                    index++;
                }
                while (index < json.length() && Character.isDigit(json.charAt(index))) {
                    index++;
                }
            }
            String slice = json.substring(start, index);
            if (isDouble) {
                return Double.parseDouble(slice);
            }
            long value = Long.parseLong(slice);
            if (value >= Integer.MIN_VALUE && value <= Integer.MAX_VALUE) {
                return (int) value;
            }
            return value;
        }

        /**
         * Consumes a JSON literal keyword ({@code true}, {@code false}, {@code null}).
         *
         * @param literal expected keyword text
         * @param value   value to return if matched
         * @return {@code value}
         */
        private Object parseLiteral(String literal, Object value) {
            if (!json.startsWith(literal, index)) {
                throw new JsonParseException("Expected " + literal, index);
            }
            index += literal.length();
            return value;
        }

        /**
         * Advances the cursor past the expected character (after optional whitespace).
         *
         * @param expected single character token
         */
        private void expect(char expected) {
            skipWhitespace();
            if (index >= json.length() || json.charAt(index) != expected) {
                throw new JsonParseException("Expected '" + expected + "'", index);
            }
            index++;
        }

        /**
         * @param c character to check at current position (ignoring whitespace)
         * @return {@code true} if the next non-whitespace character equals {@code c}
         */
        private boolean peek(char c) {
            return index < json.length() && json.charAt(index) == c;
        }

        /**
         * Skips ASCII whitespace characters forward.
         */
        private void skipWhitespace() {
            while (index < json.length()) {
                char c = json.charAt(index);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    index++;
                } else {
                    break;
                }
            }
        }
    }
}
