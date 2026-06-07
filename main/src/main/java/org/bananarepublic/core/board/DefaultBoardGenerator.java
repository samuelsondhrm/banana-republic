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
import org.bananarepublic.api.domain.Harbor;

/**
 * DefaultBoardGenerator represents the Default board generator class.
 */
public class DefaultBoardGenerator implements BoardGenerator {
    /**
     * The random.
     */
    private final Random random;
    /**
     * The hex radius.
     */
    private final int hexRadius = 2;

    /**
     * Constructs a new DefaultBoardGenerator.
     *
     * @param seed the seed
     */
    public DefaultBoardGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Generate tiles.
     *
     * @return the generate tiles value
     */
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

        List<EdgePos> coastEdges = new ArrayList<>();
        for (Hex hex : hexList) {
            int q = hex.q();
            int r = hex.r();
            int s = hex.s();

            // NORTH_WEST
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.NORTH_WEST))) {
                coastEdges.add(new EdgePos(hex, EdgePos.Orientation.NORTH_WEST));
            }
            // WEST
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.WEST))) {
                coastEdges.add(new EdgePos(hex, EdgePos.Orientation.WEST));
            }
            // SOUTH_WEST
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.SOUTH_WEST))) {
                coastEdges.add(new EdgePos(hex, EdgePos.Orientation.SOUTH_WEST));
            }
            // NORTH_EAST (canonical: neighbor (q+1, r-1)'s SOUTH_WEST)
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.NORTH_EAST))) {
                coastEdges.add(new EdgePos(new Hex(q + 1, r - 1, s), EdgePos.Orientation.SOUTH_WEST));
            }
            // EAST (canonical: neighbor (q+1, r)'s WEST)
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.EAST))) {
                coastEdges.add(new EdgePos(new Hex(q + 1, r, s - 1), EdgePos.Orientation.WEST));
            }
            // SOUTH_EAST (canonical: neighbor (q, r+1)'s NORTH_WEST)
            if (!hexSet.contains(hex.getNeighbor(Hex.Direction.SOUTH_EAST))) {
                coastEdges.add(new EdgePos(new Hex(q, r + 1, s - 1), EdgePos.Orientation.NORTH_WEST));
            }
        }

        // Sort by polar angle around center (0,0) to get circular order
        coastEdges.sort((e1, e2) -> {
            VertexPos[] v1 = getVerticesForEdge(e1);
            VertexPos[] v2 = getVerticesForEdge(e2);

            double[] p1a = getVertexCoords(v1[0]);
            double[] p1b = getVertexCoords(v1[1]);
            double[] p2a = getVertexCoords(v2[0]);
            double[] p2b = getVertexCoords(v2[1]);

            double m1x = (p1a[0] + p1b[0]) / 2.0;
            double m1y = (p1a[1] + p1b[1]) / 2.0;
            double m2x = (p2a[0] + p2b[0]) / 2.0;
            double m2y = (p2a[1] + p2b[1]) / 2.0;

            double a1 = Math.atan2(m1y, m1x);
            double a2 = Math.atan2(m2y, m2x);
            return Double.compare(a1, a2);
        });

        return coastEdges;
    }

    /**
     * Gets the vertex coords.
     *
     * @param position the position
     * @return the get vertex coords value
     */
    private double[] getVertexCoords(VertexPos position) {
        int q = position.coordinate().q();
        int r = position.coordinate().r();
        double cx = Math.sqrt(3) * (q + r / 2.0);
        double cy = -1.5 * r;
        if (position.orientation() == VertexPos.Orientation.NORTH) {
            cy -= 1.0;
        } else {
            cy += 1.0;
        }
        return new double[] { cx, cy };
    }

    /**
     * Gets the vertices for edge.
     *
     * @param edge the edge
     * @return the get vertices for edge value
     */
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

    /**
     * Generate harbors.
     *
     * @return the generate harbors value
     */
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
