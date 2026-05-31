package org.bananarepublic.core.board;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Board represents the board containing grids.
 * 
 * <h4>Coordinate conventions (pointy-top hexagons)</h4>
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
public class Board {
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
     * Constructs a board from a collection of tiles and a list of harbors.
     *
     * <All Vertex and Edge objects are derived automatically
     * from the tile coordinates using the canonical adjacency formulas. Shared
     * vertices and edges between adjacent tiles are deduplicated by their
     * canonical position key.
     *
     * @param tileCollection The set of land tiles that define the board.
     * @param harbors        The list of harbors to place on the board.
     * @throws IllegalArgumentException if two tiles share the same coordinate.
     */
    public Board(BoardGenerator generator) {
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

        // TODO: add assertions/thows excapetions to check that harbor vertex positions
        // are valid coastal vertices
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

    public List<Harbor> getHarbors() {
        return harbors;
    }
}
