package org.bananarepublic.core.board;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.EdgePos;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.VertexPos;
import org.bananarepublic.api.domain.Harbor;

/**
 * Board represents the board containing grids.
 * 
 * Coordinate conventions (pointy-top hexagons)
 * 
 * <pre>
 *       NORTH(q,r,s)
 *      /            \
 * NW edge          NE edge = SW of NE(q,r,s)
 *    |                |
 * W  edge          E  edge = W  of  E(q,r,s)
 *      \            /
 *       SOUTH(q,r,s)
 * </pre>
 */
public class DefaultBoard implements Board {
    /**
     * Map of tile keys to Tile objects
     */
    private final Map<Hex, Tile> tiles;

    /**
     * Map of vertex keys to Vertex objects
     */
    private final Map<VertexPos, Vertex> vertices;

    /**
     * Map of edge keys to Edge objects
     */
    private final Map<EdgePos, Edge> edges;

    /**
     * List of harbors on the board
     */
    private final List<Harbor> harbors;

    /**
     * The purple nimon position.
     */
    private Hex purpleNimonPosition;

    /**
     * Constructs a board from a collection of tiles and a list of harbors.
     *
     * All Vertex and Edge objects are derived automatically
     * from the tile coordinates using the canonical adjacency formulas. Shared
     * vertices and edges between adjacent tiles are deduplicated by their
     * canonical position key.
     *
     * @param generator the BoardGenerator to use for generating the board layout
     * @throws IllegalArgumentException if two tiles share the same coordinate.
     */
    public DefaultBoard(BoardGenerator generator) {
        Collection<Tile> tileCollection = generator.generateTiles();
        List<Harbor> harbors = generator.generateHarbors();

        Map<Hex, Tile> tilesMap = new HashMap<>();
        for (Tile tile : tileCollection) {
            if (tilesMap.put(tile.coordinate(), tile) != null) {
                throw new IllegalArgumentException("Duplicate tile coordinate: " + tile.coordinate());
            }
        }
        this.tiles = Collections.unmodifiableMap(tilesMap);

        Map<VertexPos, Vertex> verticesMap = new LinkedHashMap<>();
        Map<EdgePos, Edge> edgesMap = new LinkedHashMap<>();

        for (Tile tile : tileCollection) {
            Hex h = tile.coordinate();
            int q = h.q(), r = h.r(), s = h.s();

            // --- 6 canonical vertices of this tile ---
            List.of(
                    new VertexPos(h, VertexPos.Orientation.NORTH), // top
                    new VertexPos(new Hex(q + 1, r - 1, s), VertexPos.Orientation.SOUTH), // top-right
                    new VertexPos(new Hex(q, r + 1, s - 1), VertexPos.Orientation.NORTH), // bottom-right
                    new VertexPos(h, VertexPos.Orientation.SOUTH), // bottom
                    new VertexPos(new Hex(q - 1, r + 1, s), VertexPos.Orientation.NORTH), // bottom-left
                    new VertexPos(new Hex(q, r - 1, s + 1), VertexPos.Orientation.SOUTH) // top-left
            ).forEach(pos -> verticesMap.putIfAbsent(pos, new Vertex(pos)));

            // --- 6 canonical edges of this tile ---
            List.of(
                    new EdgePos(h, EdgePos.Orientation.NORTH_WEST), // top-left
                    new EdgePos(h, EdgePos.Orientation.WEST), // left
                    new EdgePos(h, EdgePos.Orientation.SOUTH_WEST), // bottom-left
                    new EdgePos(new Hex(q + 1, r - 1, s), EdgePos.Orientation.SOUTH_WEST), // top-right
                    new EdgePos(new Hex(q + 1, r, s - 1), EdgePos.Orientation.WEST), // right
                    new EdgePos(new Hex(q, r + 1, s - 1), EdgePos.Orientation.NORTH_WEST) // bottom-right
            ).forEach(pos -> edgesMap.putIfAbsent(pos, new Edge(pos)));
        }

        this.vertices = Collections.unmodifiableMap(verticesMap);
        this.edges = Collections.unmodifiableMap(edgesMap);
        this.harbors = Collections.unmodifiableList(harbors);

        validateGeneratedBoard(tileCollection);
        validateHarbors(this.harbors);

        tileCollection.forEach(tile -> tile.setPurpleNimon(false));
        tileCollection.stream()
                .filter(tile -> tile.type() == Tile.Type.DESERT)
                .findAny().ifPresent(tile -> {
                    tile.setPurpleNimon(true);
                    purpleNimonPosition = tile.coordinate();
                });

    }

    /**
     * Validate generated board.
     *
     * @param tileCollection the tile collection
     */
    private void validateGeneratedBoard(Collection<Tile> tileCollection) {
        if (tileCollection.size() != 19) {
            throw new IllegalArgumentException("A standard board must contain exactly 19 tiles");
        }

        Map<Tile.Type, Integer> typeCounts = new EnumMap<>(Tile.Type.class);
        Map<Integer, Integer> tokenCounts = new HashMap<>();
        int desertCount = 0;
        int premarkedPurpleNimonCount = 0;

        for (Tile tile : tileCollection) {
            typeCounts.merge(tile.type(), 1, Integer::sum);
            if (tile.type() == Tile.Type.DESERT) {
                desertCount++;
                if (tile.number() != 0) {
                    throw new IllegalArgumentException("Desert tile must have token number 0");
                }
            } else {
                if (tile.number() == 7 || tile.number() < 2 || tile.number() > 12) {
                    throw new IllegalArgumentException("Invalid production token: " + tile.number());
                }
                tokenCounts.merge(tile.number(), 1, Integer::sum);
            }
            if (tile.hasPurpleNimon()) {
                premarkedPurpleNimonCount++;
            }
        }

        requireCount(typeCounts, Tile.Type.FOREST, 4);
        requireCount(typeCounts, Tile.Type.HILL, 3);
        requireCount(typeCounts, Tile.Type.FIELD, 4);
        requireCount(typeCounts, Tile.Type.MOUNTAIN, 3);
        requireCount(typeCounts, Tile.Type.GARDEN, 4);
        requireCount(typeCounts, Tile.Type.DESERT, 1);

        Map<Integer, Integer> expectedTokens = Map.of(
                2, 1, 3, 2, 4, 2, 5, 2, 6, 2,
                8, 2, 9, 2, 10, 2, 11, 2, 12, 1);
        if (!tokenCounts.equals(expectedTokens)) {
            throw new IllegalArgumentException("Invalid production token distribution: " + tokenCounts);
        }
        if (desertCount != 1) {
            throw new IllegalArgumentException("A standard board must have exactly one desert");
        }
        if (premarkedPurpleNimonCount > 1) {
            throw new IllegalArgumentException("Generated board cannot premark multiple Purple Nimon tiles");
        }
    }

    /**
     * Require count.
     *
     * @param counts the counts
     * @param type the type
     * @param expected the expected
     */
    private void requireCount(Map<Tile.Type, Integer> counts, Tile.Type type, int expected) {
        int actual = counts.getOrDefault(type, 0);
        if (actual != expected) {
            throw new IllegalArgumentException("Expected " + expected + " " + type + " tiles but found " + actual);
        }
    }

    /**
     * Validate harbors.
     *
     * @param harbors the harbors
     */
    private void validateHarbors(List<Harbor> harbors) {
        if (harbors.size() != 9) {
            throw new IllegalArgumentException("A standard board must contain exactly 9 harbors");
        }

        for (Harbor harbor : harbors) {
            Vertex v0 = vertices.get(harbor.getV0());
            Vertex v1 = vertices.get(harbor.getV1());
            if (v0 == null || v1 == null) {
                throw new IllegalArgumentException("Harbor references a vertex outside the board");
            }
            if (getAdjacentTiles(v0).size() >= 3 || getAdjacentTiles(v1).size() >= 3) {
                throw new IllegalArgumentException("Harbor vertices must be coastal vertices");
            }

            boolean onCoastalEdge = edges.values().stream()
                    .filter(edge -> getAdjacentTiles(edge).size() == 1)
                    .map(this::getEndpoints)
                    .anyMatch(endpoints -> endpoints.contains(v0) && endpoints.contains(v1));
            if (!onCoastalEdge) {
                throw new IllegalArgumentException("Harbor vertices must share a coastal edge");
            }
        }
    }

    /**
     * Gets the purple nimon position.
     *
     * @return the get purple nimon position value
     */
    public Hex getPurpleNimonPosition() {
        return purpleNimonPosition;
    }

    /**
     * Moves the robber to the given tile (used when restoring saved games).
     *
     * @param coordinate hex coordinate of the new robber tile
     */
    public void setRobberTile(Hex coordinate) {
        if (purpleNimonPosition != null) {
            Tile current = tiles.get(purpleNimonPosition);
            if (current != null) {
                current.setPurpleNimon(false);
            }
        }
        Tile target = tiles.get(coordinate);
        if (target == null) {
            throw new IllegalArgumentException("Robber tile not on board: " + coordinate);
        }
        target.setPurpleNimon(true);
        purpleNimonPosition = coordinate;
    }

    /**
     * Getter for tile
     * 
     * @param coordinate the coordinate of the tile to query
     * @return an Optional containing the tile if it exists, or empty if not
     */
    public Optional<Tile> getTile(Hex coordinate) {
        return Optional.ofNullable(tiles.get(coordinate));
    }

    /**
     * Returns all tiles on the board.
     * 
     * @return collection of all tiles on the board
     */
    public Collection<Tile> getTiles() {
        return tiles.values();
    }

    /**
     * Returns the (up to) 6 vertices that surround this tile, in clockwise order
     * starting from the top.
     * 
     * @param tile the tile to query
     * @return list of vertices surrounding the tile
     */
    public List<Vertex> getVertices(Tile tile) {
        Hex h = tile.coordinate();
        int q = h.q(), r = h.r(), s = h.s();
        return List.of(
                new VertexPos(h, VertexPos.Orientation.NORTH),
                new VertexPos(new Hex(q + 1, r - 1, s), VertexPos.Orientation.SOUTH),
                new VertexPos(new Hex(q, r + 1, s - 1), VertexPos.Orientation.NORTH),
                new VertexPos(h, VertexPos.Orientation.SOUTH),
                new VertexPos(new Hex(q - 1, r + 1, s), VertexPos.Orientation.NORTH),
                new VertexPos(new Hex(q, r - 1, s + 1), VertexPos.Orientation.SOUTH)).stream()
                .map(vertices::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Returns the (up to) 6 edges that border this tile, in clockwise order
     * starting from the top-left edge.
     * 
     * @param tile the tile to query
     * @return list of edges bordering the tile
     */
    public List<Edge> getEdges(Tile tile) {
        Hex h = tile.coordinate();
        int q = h.q(), r = h.r(), s = h.s();
        return List.of(
                new EdgePos(h, EdgePos.Orientation.NORTH_WEST),
                new EdgePos(h, EdgePos.Orientation.WEST),
                new EdgePos(h, EdgePos.Orientation.SOUTH_WEST),
                new EdgePos(new Hex(q + 1, r - 1, s), EdgePos.Orientation.SOUTH_WEST),
                new EdgePos(new Hex(q + 1, r, s - 1), EdgePos.Orientation.WEST),
                new EdgePos(new Hex(q, r + 1, s - 1), EdgePos.Orientation.NORTH_WEST)).stream()
                .map(edges::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Returns the vertex at the given position, if it exists.
     * 
     * @param position the position of the vertex to query
     * @return an Optional containing the vertex if it exists, or empty if not
     */
    public Optional<Vertex> getVertex(VertexPos position) {
        return Optional.ofNullable(vertices.get(position));
    }

    /**
     * Returns all vertices on the board.
     * 
     * @return collection of all vertices on the board
     */
    public Collection<Vertex> getVertices() {
        return vertices.values();
    }

    /**
     * Returns the edges (up to 3) that meet at this vertex.
     *
     * @param vertex the vertex to query
     * @return list of edges meeting at the vertex
     */
    public List<Edge> getAdjacentEdges(Vertex vertex) {
        Hex h = vertex.position().coordinate();
        int q = h.q(), r = h.r(), s = h.s();
        List<EdgePos> positions = switch (vertex.position().orientation()) {
            case NORTH -> List.of(
                    new EdgePos(h, EdgePos.Orientation.NORTH_WEST),
                    new EdgePos(new Hex(q + 1, r - 1, s), EdgePos.Orientation.SOUTH_WEST),
                    new EdgePos(new Hex(q + 1, r - 1, s), EdgePos.Orientation.WEST));
            case SOUTH -> List.of(
                    new EdgePos(h, EdgePos.Orientation.SOUTH_WEST),
                    new EdgePos(new Hex(q, r + 1, s - 1), EdgePos.Orientation.NORTH_WEST),
                    new EdgePos(new Hex(q, r + 1, s - 1), EdgePos.Orientation.WEST));
        };
        return positions.stream()
                .map(edges::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Returns the vertices (up to 3) directly connected to this vertex by an edge.
     * Used for enforcing the distance rule during settlement placement.
     *
     * @param vertex the vertex to query
     * @return list of vertices directly connected to the given vertex by an edge
     */
    public List<Vertex> getAdjacentVertices(Vertex vertex) {
        Hex h = vertex.position().coordinate();
        int q = h.q(), r = h.r(), s = h.s();
        List<VertexPos> positions = switch (vertex.position().orientation()) {
            case NORTH -> List.of(
                    new VertexPos(new Hex(q + 1, r - 1, s), VertexPos.Orientation.SOUTH),
                    new VertexPos(new Hex(q, r - 1, s + 1), VertexPos.Orientation.SOUTH),
                    new VertexPos(new Hex(q + 1, r - 2, s + 1), VertexPos.Orientation.SOUTH));
            case SOUTH -> List.of(
                    new VertexPos(new Hex(q - 1, r + 1, s), VertexPos.Orientation.NORTH),
                    new VertexPos(new Hex(q, r + 1, s - 1), VertexPos.Orientation.NORTH),
                    new VertexPos(new Hex(q - 1, r + 2, s - 1), VertexPos.Orientation.NORTH));
        };
        return positions.stream()
                .map(vertices::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Returns the tiles (1-3) that share this vertex.
     *
     * @param vertex the vertex to query
     * @return list of tiles sharing the vertex
     */
    public List<Tile> getAdjacentTiles(Vertex vertex) {
        Hex h = vertex.position().coordinate();
        int q = h.q(), r = h.r(), s = h.s();
        List<Hex> coords = switch (vertex.position().orientation()) {
            case NORTH -> List.of(h, new Hex(q + 1, r - 1, s), new Hex(q, r - 1, s + 1));
            case SOUTH -> List.of(h, new Hex(q - 1, r + 1, s), new Hex(q, r + 1, s - 1));
        };
        return coords.stream()
                .map(tiles::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Returns the edge at the given position, if it exists.
     * 
     * @param position canonical position of the edge to query
     * @return Optional containing the edge if it exists, or empty if not
     */
    public Optional<Edge> getEdge(EdgePos position) {
        return Optional.ofNullable(edges.get(position));
    }

    /**
     * Returns all edges on the board.
     * 
     * @return collection of all edges on the board
     */
    public Collection<Edge> getEdges() {
        return edges.values();
    }

    /**
     * Returns the 2 vertices at the endpoints of this edge.
     * 
     * @param edge the edge to query
     * @return list of vertices at the endpoints of the edge
     */
    public List<Vertex> getEndpoints(Edge edge) {
        Hex h = edge.position().coordinate();
        int q = h.q(), r = h.r(), s = h.s();
        List<VertexPos> positions = switch (edge.position().orientation()) {
            case NORTH_WEST -> List.of(
                    new VertexPos(h, VertexPos.Orientation.NORTH),
                    new VertexPos(new Hex(q, r - 1, s + 1), VertexPos.Orientation.SOUTH));
            case WEST -> List.of(
                    new VertexPos(new Hex(q, r - 1, s + 1), VertexPos.Orientation.SOUTH),
                    new VertexPos(new Hex(q - 1, r + 1, s), VertexPos.Orientation.NORTH));
            case SOUTH_WEST -> List.of(
                    new VertexPos(new Hex(q - 1, r + 1, s), VertexPos.Orientation.NORTH),
                    new VertexPos(h, VertexPos.Orientation.SOUTH));
        };
        return positions.stream()
                .map(vertices::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Returns the tiles (1-2) that share this edge.
     *
     * @param edge the edge to query
     * @return list of tiles sharing the edge
     */
    public List<Tile> getAdjacentTiles(Edge edge) {
        Hex h = edge.position().coordinate();
        int q = h.q(), r = h.r(), s = h.s();
        List<Hex> coords = switch (edge.position().orientation()) {
            case NORTH_WEST -> List.of(h, new Hex(q, r - 1, s + 1));
            case WEST -> List.of(h, new Hex(q - 1, r, s + 1));
            case SOUTH_WEST -> List.of(h, new Hex(q - 1, r + 1, s));
        };
        return coords.stream()
                .map(tiles::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Gets the harbors.
     *
     * @return the get harbors value
     */
    public List<Harbor> getHarbors() {
        return harbors;
    }

    // === String ID helpers for BoardRenderer ===

    /**
     * Vertex pos to id.
     *
     * @param pos the pos
     * @return the vertex pos to id value
     */
    public static String vertexPosToId(VertexPos pos) {
        return pos.coordinate().q() + "," + pos.coordinate().r() + "," + pos.orientation().name();
    }

    /**
     * Edge pos to id.
     *
     * @param pos the pos
     * @return the edge pos to id value
     */
    public static String edgePosToId(EdgePos pos) {
        return pos.coordinate().q() + "," + pos.coordinate().r() + "," + pos.orientation().name();
    }

    /**
     * Gets the vertex by id.
     *
     * @param id the id
     * @return the get vertex by id value
     */
    public Vertex getVertexById(String id) {
        String[] parts = id.split(",");
        int q = Integer.parseInt(parts[0]);
        int r = Integer.parseInt(parts[1]);
        VertexPos.Orientation orientation = VertexPos.Orientation.valueOf(parts[2]);
        return vertices.get(new VertexPos(new Hex(q, r), orientation));
    }

    /**
     * Gets the edge by id.
     *
     * @param id the id
     * @return the get edge by id value
     */
    public Edge getEdgeById(String id) {
        String[] parts = id.split(",");
        int q = Integer.parseInt(parts[0]);
        int r = Integer.parseInt(parts[1]);
        EdgePos.Orientation orientation = EdgePos.Orientation.valueOf(parts[2]);
        return edges.get(new EdgePos(new Hex(q, r), orientation));
    }

    /**
     * Gets the tile by id.
     *
     * @param id the id
     * @return the get tile by id value
     */
    public Tile getTileById(String id) {
        String[] parts = id.split(",");
        int q = Integer.parseInt(parts[0]);
        int r = Integer.parseInt(parts[1]);
        return tiles.get(new Hex(q, r));
    }

    /**
     * Gets the adjacent edges.
     *
     * @param edge the edge
     * @return the get adjacent edges value
     */
    @Override
    public List<Edge> getAdjacentEdges(Edge edge) {
        return getEndpoints(edge).stream()
                .flatMap(vertex -> getAdjacentEdges(vertex).stream())
                .filter(adjacent -> adjacent != edge)
                .distinct()
                .toList();
    }
}
