package org.bananarepublic.core.board;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.board.EdgePos;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.VertexPos;
import org.bananarepublic.api.model.Harbor;

public class DefaultBoardGenerator implements BoardGenerator {
    private final Random random;
    private final int hexRadius = 2;

    public DefaultBoardGenerator(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public Collection<Tile> generateTiles() {
        List<Tile.Type> tileTypes = new ArrayList<>(Arrays.asList(
                Tile.Type.FOREST, Tile.Type.FOREST, Tile.Type.FOREST, Tile.Type.FOREST,
                Tile.Type.HILL, Tile.Type.HILL, Tile.Type.HILL,
                Tile.Type.FIELD, Tile.Type.FIELD, Tile.Type.FIELD, Tile.Type.FIELD,
                Tile.Type.MOUNTAIN, Tile.Type.MOUNTAIN, Tile.Type.MOUNTAIN,
                Tile.Type.GARDEN, Tile.Type.GARDEN, Tile.Type.GARDEN, Tile.Type.GARDEN,
                Tile.Type.DESERT)); // 19 total

        List<Integer> tileNumbers = new ArrayList<>(Arrays.asList(
                2, 3, 3, 4, 4, 5, 5, 6, 6, 8, 8, 9, 9, 10, 10, 11, 11, 12)); // 18 total (no DESERT)

        java.util.Collections.shuffle(tileTypes, random);
        java.util.Collections.shuffle(tileNumbers, random);

        List<Hex> hexCoordinates = new ArrayList<>();
        for (int q = -hexRadius; q <= hexRadius; q++) {
            int r1 = Math.max(-hexRadius, -q - hexRadius);
            int r2 = Math.min(hexRadius, -q + hexRadius);
            for (int r = r1; r <= r2; r++) {
                hexCoordinates.add(new Hex(q, r));
            }
        }

        Collection<Tile> generatedTiles = new ArrayList<>();
        int numberIndex = 0;
        for (int i = 0; i < tileTypes.size(); i++) {
            Hex coordinate = hexCoordinates.get(i);
            Tile.Type type = tileTypes.get(i);
            int number = (type == Tile.Type.DESERT) ? 0 : tileNumbers.get(numberIndex++);
            generatedTiles.add(new Tile(coordinate, number, type));
        }

        return generatedTiles;
    }

    /**
     * Enumerates the 18 border edges of the radius-2 hex grid in a consistent
     * order.
     * An edge (hex, orientation) is a border edge if the adjacent hex is outside
     * the grid.
     */
    private List<EdgePos> getOrderedCoastEdges() {
        Set<Hex> hexSet = new HashSet<>();
        List<Hex> hexList = new ArrayList<>();
        for (int q = -hexRadius; q <= hexRadius; q++) {
            int r1 = Math.max(-hexRadius, -q - hexRadius);
            int r2 = Math.min(hexRadius, -q + hexRadius);
            for (int r = r1; r <= r2; r++) {
                Hex h = new Hex(q, r);
                hexSet.add(h);
                hexList.add(h);
            }
        }

        // For each canonical edge orientation, check if the neighboring hex is outside
        // the grid
        // Direction mapping: NW edge → NW neighbor (0,-1,+1), W edge → W neighbor
        // (-1,0,+1), SW edge → SW neighbor (-1,+1,0)
        List<EdgePos> coastEdges = new ArrayList<>();
        for (Hex hex : hexList) {
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.NORTH_WEST))) {
                coastEdges.add(new EdgePos(hex, EdgePos.Orientation.NORTH_WEST));
            }
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.WEST))) {
                coastEdges.add(new EdgePos(hex, EdgePos.Orientation.WEST));
            }
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.SOUTH_WEST))) {
                coastEdges.add(new EdgePos(hex, EdgePos.Orientation.SOUTH_WEST));
            }
        }
        return coastEdges; // Should be exactly 18 for hexRadius=2
    }

    private VertexPos[] getVerticesForEdge(EdgePos edge) {
        Hex hex = edge.coordinate();
        VertexPos[] v = new VertexPos[2];
        switch (edge.orientation()) {
            case NORTH_WEST -> {
                v[0] = new VertexPos(hex, VertexPos.Orientation.NORTH);
                v[1] = new VertexPos(hex.getNeighbor(Hex.Direction.NORTH_WEST), VertexPos.Orientation.SOUTH);
            }
            case WEST -> {
                v[0] = new VertexPos(hex.getNeighbor(Hex.Direction.NORTH_WEST), VertexPos.Orientation.SOUTH);
                v[1] = new VertexPos(hex.getNeighbor(Hex.Direction.SOUTH_WEST), VertexPos.Orientation.NORTH);
            }
            case SOUTH_WEST -> {
                v[0] = new VertexPos(hex.getNeighbor(Hex.Direction.SOUTH_WEST), VertexPos.Orientation.NORTH);
                v[1] = new VertexPos(hex, VertexPos.Orientation.SOUTH);
            }
            default -> throw new IllegalStateException("Unexpected value: " + edge.orientation());
        }
        return v;
    }

    @Override
    public List<Harbor> generateHarbors() {
        List<EdgePos> coastEdges = getOrderedCoastEdges();

        // 9 harbors: 4 GENERAL + 1 each specific resource
        List<Harbor.Type> harborTypes = new ArrayList<>(Arrays.asList(
                Harbor.Type.WOOD, Harbor.Type.BRICK, Harbor.Type.GRAIN,
                Harbor.Type.ORE, Harbor.Type.BANANA,
                Harbor.Type.GENERAL, Harbor.Type.GENERAL,
                Harbor.Type.GENERAL, Harbor.Type.GENERAL));

        java.util.Collections.shuffle(harborTypes, random);

        // Select 9 evenly-spaced coast edges (every 2nd from 18 total)
        List<EdgePos> selectedEdges = new ArrayList<>();
        int step = Math.max(1, coastEdges.size() / harborTypes.size());
        for (int i = 0; i < coastEdges.size() && selectedEdges.size() < harborTypes.size(); i += step) {
            selectedEdges.add(coastEdges.get(i));
        }

        List<Harbor> harbors = new ArrayList<>();
        for (int i = 0; i < selectedEdges.size(); i++) {
            VertexPos[] vertices = getVerticesForEdge(selectedEdges.get(i));
            harbors.add(new Harbor(harborTypes.get(i), vertices[0], vertices[1]));
        }
        return harbors;
    }
}
