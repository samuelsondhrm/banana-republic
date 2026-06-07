package org.bananarepublic.serial.snapshot;

import org.bananarepublic.api.domain.ResourceType;

import java.util.List;
import java.util.Map;

/**
 * Immutable root snapshot of a Banana Republic match (save format v1).
 * <p>
 * Loaded from JSON via
 * {@link org.bananarepublic.serial.json.GameSnapshotLoader} and intended to be
 * consumed by {@code Game.restore(...)} in the core layer. All nested types are
 * co-located here as records and enums.
 * </p>
 *
 * @param version       save format version; must be
 *                      {@value #CURRENT_FORMAT_VERSION} for this schema
 * @param timestamp     ISO-8601 time when the file was written
 * @param mapConfig     hex terrain, number tokens, robber tile, optional
 *                      harbors
 * @param players       all participants in turn order (index matches
 *                      {@link Turn#currentPlayerIndex()})
 * @param placements    structures and roads on the board graph
 * @param specialAwards holders of Longest Road and Largest Army (may be
 *                      {@code null} ids)
 * @param turn          active player, phase, timer, and last dice roll
 * @param bank          remaining supply per resource in the finite bank
 * @param deckRemaining development deck counts by card id (order not stored)
 * @param meta          optional metadata (map plugin id, save policy); may be
 *                      {@code null}
 * @see org.bananarepublic.serial.json.GameSnapshotLoader
 */
public record GameSnapshot(
        int version,
        String timestamp,
        MapConfig mapConfig,
        List<Player> players,
        Placements placements,
        SpecialAwards specialAwards,
        Turn turn,
        Map<ResourceType, Integer> bank,
        Map<String, Integer> deckRemaining,
        Meta meta) {

    /** Supported {@link #version()} for files produced by this codebase. */
    public static final int CURRENT_FORMAT_VERSION = 1;

    /**
     * Defensive copy of list and map components so snapshots stay immutable.
     */
    public GameSnapshot {
        players = List.copyOf(players);
        bank = Map.copyOf(bank);
        deckRemaining = Map.copyOf(deckRemaining);
    }

    /**
     * Static map layout: one entry per hex tile plus robber position.
     *
     * @param tiles         all board tiles (19 on the standard map)
     * @param robberTileKey tile key {@code "x,y"} where Nimon Ungu currently sits
     * @param harbors       coastal harbors; empty when standard
     *                      {@code initHarbor()} is used on load
     */
    public record MapConfig(
            List<Tile> tiles,
            String robberTileKey,
            List<HarborConfig> harbors) {
        /**
         * Copies tile and harbor lists so callers cannot mutate internal state.
         */
        public MapConfig {
            tiles = List.copyOf(tiles);
            harbors = harbors == null ? List.of() : List.copyOf(harbors);
        }
    }

    /**
     * Single hex cell on the board.
     *
     * @param key     tile identifier {@code "gridX,gridY"} (matches {@code Board}
     *                tile keys)
     * @param terrain terrain type producing resources (or desert)
     * @param number  production token (0 on desert)
     */
    public record Tile(String key, org.bananarepublic.api.board.Tile.Type terrain, int number) {
    }

    /**
     * Harbor placed on two coastal vertices (optional in save file for standard
     * maps).
     *
     * @param type      harbor trade type (general or resource-specific)
     * @param vertexId0 first vertex id
     * @param vertexId1 second vertex id
     */
    public record HarborConfig(
            org.bananarepublic.api.domain.Harbor.Type type,
            String vertexId0,
            String vertexId1) {
    }

    /**
     * Per-player inventory and supply pieces not placed on the board.
     *
     * @param id             stable player id used by {@link Structure#ownerId()}
     *                       and {@link Road#ownerId()}
     * @param name           display name
     * @param colorId        UI / piece color key
     * @param resources      resource cards in hand
     * @param devCardsInHand development cards in hand (counts per save id, e.g.
     *                       {@code KNIGHT})
     * @param roadsLeft      unused road pieces in supply
     * @param postsLeft      unused post (Pos Pantau) pieces in supply
     * @param labsLeft       unused lab pieces in supply
     * @param playedKnights  revealed Penjaga cards played (Largest Army tracking)
     * @param victoryPoints  total VP including hidden prestige cards
     * @param isActive       whether this player is the current active player
     */
    public record Player(
            int id,
            String name,
            String colorId,
            Map<ResourceType, Integer> resources,
            Map<String, Integer> devCardsInHand,
            int roadsLeft,
            int postsLeft,
            int labsLeft,
            int playedKnights,
            int victoryPoints,
            boolean isActive) {
        /**
         * Copies resource and development card maps.
         */
        public Player {
            resources = Map.copyOf(resources);
            devCardsInHand = devCardsInHand == null ? Map.of() : Map.copyOf(devCardsInHand);
        }
    }

    /**
     * All buildings currently on the board graph.
     *
     * @param structures posts and labs on vertices
     * @param roads      transport pipes on edges
     */
    public record Placements(List<Structure> structures, List<Road> roads) {
        /**
         * Normalizes null lists to empty immutable lists.
         */
        public Placements {
            structures = structures == null ? List.of() : List.copyOf(structures);
            roads = roads == null ? List.of() : List.copyOf(roads);
        }
    }

    /**
     * Structure on a vertex intersection.
     *
     * @param vertexId vertex id string
     * @param ownerId  {@link Player#id()} of the owner
     * @param type     post or laboratory
     */
    public record Structure(String vertexId, int ownerId, org.bananarepublic.api.domain.Structure.Type type) {
    }

    /**
     * Road on an edge.
     *
     * @param edgeId  edge id string
     * @param ownerId {@link Player#id()} of the owner
     */
    public record Road(String edgeId, int ownerId) {
    }

    /**
     * Special award cards (Longest Road, Largest Army).
     *
     * @param longestRoadHolderId player id holding Longest Road, or {@code null}
     * @param largestArmyHolderId player id holding Largest Army, or {@code null}
     */
    public record SpecialAwards(Integer longestRoadHolderId, Integer largestArmyHolderId) {
    }

    /**
     * High-level turn state for save/resume (mirrors core game flow).
     */
    public enum TurnPhase {
        /** First setup round: each player places one post and one road. */
        SETUP_ROUND_1,
        /** Second setup round: post, road, then initial resources. */
        SETUP_ROUND_2,
        /** Rolling to determine play order before the main game. */
        DETERMINE_ORDER,
        /** Active player must roll dice. */
        ROLL_DICE,
        /** Resolving production for the rolled number (not 7). */
        PRODUCTION,
        /** Discarding down to 7 cards after a 7 is rolled. */
        DISCARD,
        /** Moving Nimon Ungu and optional steal. */
        MOVE_ROBBER,
        /** Trade/build phase (90s timer applies). */
        TRADE_BUILD,
        /** Match finished. */
        GAME_OVER
    }

    /**
     * Last dice values shown on the table.
     *
     * @param d1 first die (1-6, or 0 if not yet rolled this turn)
     * @param d2 second die (1-6, or 0 if not yet rolled this turn)
     */
    public record Dice(int d1, int d2) {
    }

    /**
     * Whose turn it is and where they are in the turn sequence.
     *
     * @param currentPlayerIndex    index into {@link GameSnapshot#players()}
     * @param phase                 current {@link TurnPhase}
     * @param timerSecondsLeft      seconds left on trade/build timer (0-90)
     * @param lastDice              dice from the current or last roll in this turn
     * @param devCardBoughtThisTurn if true, bought dev card cannot be played this
     *                              turn
     * @param robberPhaseComplete   if true, robber move (and steal) finished after
     *                              a 7
     */
    public record Turn(
            int currentPlayerIndex,
            TurnPhase phase,
            int timerSecondsLeft,
            Dice lastDice,
            boolean devCardBoughtThisTurn,
            boolean robberPhaseComplete) {
    }

    /**
     * Optional file metadata (not required for core restore).
     *
     * @param mapGeneratorId plugin or {@code "standard"} map generator id
     * @param savePolicy     e.g. {@code "MID_TURN"} vs end-of-turn only
     */
    public record Meta(String mapGeneratorId, String savePolicy) {
    }
}
