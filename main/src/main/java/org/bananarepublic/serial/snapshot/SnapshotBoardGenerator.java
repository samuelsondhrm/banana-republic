package org.bananarepublic.serial.snapshot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.VertexPos;
import org.bananarepublic.api.domain.Harbor;
import org.bananarepublic.core.board.DefaultBoardGenerator;

/**
 * Builds a board layout from a {@link GameSnapshot.MapConfig} (no random
 * shuffle).
 */
public final class SnapshotBoardGenerator implements BoardGenerator {

    /**
     * The map config.
     */
    private final GameSnapshot.MapConfig mapConfig;
    /**
     * The harbor seed.
     */
    private final long harborSeed;

    /**
     * Constructs a board generator from saved map data.
     *
     * @param mapConfig  saved map layout
     * @param harborSeed seed for default harbors when the save has an empty harbor
     *                   list
     */
    public SnapshotBoardGenerator(GameSnapshot.MapConfig mapConfig, long harborSeed) {
        this.mapConfig = mapConfig;
        this.harborSeed = harborSeed;
    }

    /**
     * Generate tiles.
     *
     * @return the generate tiles value
     */
    @Override
    public Collection<Tile> generateTiles() {
        List<Tile> tiles = new ArrayList<>();
        for (GameSnapshot.Tile snapTile : mapConfig.tiles()) {
            Hex hex = parseTileKey(snapTile.key());
            tiles.add(new Tile(hex, snapTile.number(), snapTile.terrain()));
        }
        return tiles;
    }

    /**
     * Generate harbors.
     *
     * @return the generate harbors value
     */
    @Override
    public List<Harbor> generateHarbors() {
        if (mapConfig.harbors() != null && !mapConfig.harbors().isEmpty()) {
            List<Harbor> harbors = new ArrayList<>();
            for (GameSnapshot.HarborConfig config : mapConfig.harbors()) {
                VertexPos v0 = parseVertexId(config.vertexId0());
                VertexPos v1 = parseVertexId(config.vertexId1());
                harbors.add(new Harbor(config.type(), v0, v1));
            }
            return harbors;
        }
        return new DefaultBoardGenerator(harborSeed).generateHarbors();
    }

    /**
     * Parses tile key {@code "q,r"} (legacy {@code "x,y"} axial keys are treated as
     * q,r).
     *
     * @param key the saved tile key
     * @return parsed hex coordinate
     */
    static Hex parseTileKey(String key) {
        String[] parts = key.split(",");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid tile key: " + key);
        }
        int q = Integer.parseInt(parts[0].trim());
        int r = Integer.parseInt(parts[1].trim());
        return new Hex(q, r);
    }

    /**
     * Parses vertex id {@code "q,r,ORIENTATION"}.
     *
     * @param id the saved vertex id
     * @return parsed vertex position
     */
    static VertexPos parseVertexId(String id) {
        String[] parts = id.split(",");
        if (parts.length < 3) {
            throw new IllegalArgumentException("Invalid vertex id: " + id);
        }
        int q = Integer.parseInt(parts[0].trim());
        int r = Integer.parseInt(parts[1].trim());
        VertexPos.Orientation orientation = VertexPos.Orientation.valueOf(parts[2].trim());
        return new VertexPos(new Hex(q, r), orientation);
    }
}
