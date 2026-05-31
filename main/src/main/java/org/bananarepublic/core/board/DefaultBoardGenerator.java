package org.bananarepublic.core.board;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class DefaultBoardGenerator implements BoardGenerator {
    private Random random;
    private final int hexRadius = 2;

    public DefaultBoardGenerator(int seed) {
        this.random = new Random(seed);
    }

    public Collection<Tile> generateTiles() {
        List<Tile.Type> tileTypes = List.of(
                Tile.Type.FOREST, Tile.Type.FOREST, Tile.Type.FOREST, Tile.Type.FOREST,
                Tile.Type.HILL, Tile.Type.HILL, Tile.Type.HILL,
                Tile.Type.FIELD, Tile.Type.FIELD, Tile.Type.FIELD, Tile.Type.FIELD,
                Tile.Type.MOUNTAIN, Tile.Type.MOUNTAIN, Tile.Type.MOUNTAIN,
                Tile.Type.GARDEN, Tile.Type.GARDEN, Tile.Type.GARDEN, Tile.Type.GARDEN);
        List<Integer> tileNumbers = List.of(2, 3, 3, 4, 4, 5, 5, 6, 6, 8, 8, 9, 9, 10, 10, 11, 11, 12);

        List<Tile.Type> shuffledTypes = new ArrayList<>(tileTypes);
        List<Integer> shuffledNumbers = new ArrayList<>(tileNumbers);
        java.util.Collections.shuffle(shuffledTypes, random);
        java.util.Collections.shuffle(shuffledNumbers, random);

        List<Hex> hexCoordinates = new ArrayList<>();
        for (int q = -hexRadius; q <= hexRadius; q++) {
            int r1 = Math.max(-hexRadius, -q - hexRadius);
            int r2 = Math.min(hexRadius, -q + hexRadius);
            for (int r = r1; r <= r2; r++) {
                hexCoordinates.add(new Hex(q, r));
            }
        }

        Collection<Tile> generatedTiles = new ArrayList<>();
        for (int i = 0; i < shuffledTypes.size(); i++) {
            Hex coordinate = hexCoordinates.get(i);
            int number = shuffledNumbers.get(i);
            Tile tile = new Tile(coordinate, number, shuffledTypes.get(i));
            generatedTiles.add(tile);
        }

        return generatedTiles;
    }

    private Set<EdgePos> getCoastEdges() {
        Set<EdgePos> coastEdges = new HashSet<>();

        for (int axis = 0; axis < 3; axis++) {
            for (int i = 0; i <= hexRadius; i++) {
                int q = 0, r = 0;
                switch (axis) {
                    case 0 -> { // q-axis
                        q = -hexRadius;
                        r = i - hexRadius;
                    }
                    case 1 -> { // r-axis
                        q = i - hexRadius;
                        r = -hexRadius;
                    }
                    case 2 -> { // s-axis
                        q = i - hexRadius;
                        r = i - hexRadius;
                    }
                }
                Hex coastalHex = new Hex(q, r);
                for (EdgePos.Orientation orientation : EdgePos.Orientation.values()) {
                    coastEdges.add(new EdgePos(coastalHex, orientation));
                }
            }
        }
        return coastEdges;
    }

    private VertexPos[] getVertex(EdgePos edge) {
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
                v[1] = new VertexPos(hex, VertexPos.Orientation.NORTH);
            }
            default -> throw new IllegalStateException("Unexpected value: " + edge.orientation());
        }
        return v;
    }

    public List<Harbor> generateHarbors() {
        Set<EdgePos> coastEdges = getCoastEdges();
        List<Harbor> harbors = new ArrayList<>();

        List<Harbor.Type> harborResources = List.of(Harbor.Type.values());
        for (int i = 0; i < 4; i++) {
            harborResources.add(Harbor.Type.GENERAL);
        }

        java.util.Collections.shuffle(harborResources, random);

        int index = 0;
        for (EdgePos edge : coastEdges) {
            if (index >= harborResources.size()) {
                break;
            }
            VertexPos[] vertices = getVertex(edge);
            Harbor harbor = new Harbor(harborResources.get(index), vertices[0], vertices[1]);
            harbors.add(harbor);
            index++;
        }
        return harbors;
    }
}
