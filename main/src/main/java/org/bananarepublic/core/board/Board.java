package org.bananarepublic.core.board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Board represents the board containing grids
 */
public class Board {

    /**
     * Valid tile coordinates in the hex grid layout.
     * Each row shifts to form the hexagonal board shape.
     */
    private static final int[][] VALID_TILES = {
            { 0, 2 }, { 1, 2 }, { 2, 2 }, // Row 0 (y=2): 3 tiles
            { 0, 1 }, { 1, 1 }, { 2, 1 }, { 3, 1 }, // Row 1 (y=1): 4 tiles
            { 0, 0 }, { 1, 0 }, { 2, 0 }, { 3, 0 }, { 4, 0 }, // Row 2 (y=0): 5 tiles
            { 1, -1 }, { 2, -1 }, { 3, -1 }, { 4, -1 }, // Row 3 (y=-1): 4 tiles
            { 2, -2 }, { 3, -2 }, { 4, -2 } // Row 4 (y=-2): 3 tiles
    };

    /**
     * Map of tile keys to Tile objects
     */
    private final Map<String, Tile> tiles = new HashMap<>();

    /**
     * Map of vertex keys to Vertex objects
     */
    private final Map<String, Vertex> vertices = new HashMap<>();

    /**
     * Map of edge keys to Edge objects
     */
    private final Map<String, Edge> edges = new HashMap<>();

    /**
     * List of harbors on the board
     */
    private final List<Harbor> harbors = new ArrayList<>();

    /**
     * Initialization
     */
    public Board() {
        buildGraph();
        initTerrain();
        initHarbor();
    }

    /**
     * Builds the hex graph by creating tiles, vertices, edges, and wiring their
     * connections
     */
    public void buildGraph() {
        for (int[] coord : VALID_TILES) {
            int x = coord[0];
            int y = coord[1];

            String tileKey = tKey(x, y);

            Tile tile = new Tile(x, y);
            tiles.put(tileKey, tile);

            Vertex vNorth = getOrCreateVertex(x, y, Vertex.Orientation.TOP);
            Vertex vSouth = getOrCreateVertex(x, y, Vertex.Orientation.BOTTOM);

            Vertex vNorthWest = getOrCreateVertex(x - 1, y + 1, Vertex.Orientation.BOTTOM);
            Vertex vNorthEast = getOrCreateVertex(x, y + 1, Vertex.Orientation.BOTTOM);

            Vertex vSouthWest = getOrCreateVertex(x, y - 1, Vertex.Orientation.TOP);
            Vertex vSouthEast = getOrCreateVertex(x + 1, y - 1, Vertex.Orientation.TOP);

            linkTileVertex(tile, vNorth);
            linkTileVertex(tile, vNorthWest);
            linkTileVertex(tile, vNorthEast);
            linkTileVertex(tile, vSouth);
            linkTileVertex(tile, vSouthWest);
            linkTileVertex(tile, vSouthEast);

            vNorth.addAdjacentTile(tile);
            vNorthWest.addAdjacentTile(tile);
            vNorthEast.addAdjacentTile(tile);
            vSouth.addAdjacentTile(tile);
            vSouthWest.addAdjacentTile(tile);
            vSouthEast.addAdjacentTile(tile);

            Edge eTopLeft = getOrCreateEdge(x, y, Edge.Orientation.TOP_LEFT);
            Edge eTopRight = getOrCreateEdge(x, y, Edge.Orientation.TOP_RIGHT);
            Edge eRight = getOrCreateEdge(x, y, Edge.Orientation.RIGHT);

            Edge eBottomLeft = getOrCreateEdge(x - 1, y + 1, Edge.Orientation.TOP_RIGHT);
            Edge eBottomRight = getOrCreateEdge(x, y + 1, Edge.Orientation.TOP_LEFT);
            Edge eLeft = getOrCreateEdge(x - 1, y, Edge.Orientation.RIGHT);

            tile.addEdge(eTopLeft);
            tile.addEdge(eTopRight);
            tile.addEdge(eRight);
            tile.addEdge(eBottomLeft);
            tile.addEdge(eBottomRight);
            tile.addEdge(eLeft);
            wireEdge(eTopLeft, vNorthWest, vNorth);
            wireEdge(eTopRight, vNorth, vNorthEast);
            wireEdge(eRight, vNorthEast, vSouthEast);
            wireEdge(eBottomRight, vSouth, vSouthEast);
            wireEdge(eBottomLeft, vSouthWest, vSouth);
            wireEdge(eLeft, vNorthWest, vSouthWest);
        }

        for (Vertex v : vertices.values()) {
            List<Edge> connectedEdges = v.getAdjacentEdges();
            for (Edge e1 : connectedEdges) {
                for (Edge e2 : connectedEdges) {
                    if (e1 != e2) {
                        e1.addAdjacentEdge(e2);
                    }
                }
            }
        }
    }

    /**
     * Init terrain
     * Rules:
     * hutan: 4, bukit: 3, ladang: 4, gunung: 3, kebun pisang: 4, gurun: 1
     */
    private void initTerrain() {
        List<TerrainType> terrainPool = new ArrayList<>();
        for (int i = 0; i < 4; i++)
            terrainPool.add(TerrainType.HUTAN);
        for (int i = 0; i < 4; i++)
            terrainPool.add(TerrainType.LADANG);
        for (int i = 0; i < 4; i++)
            terrainPool.add(TerrainType.KEBUN_PISANG);
        for (int i = 0; i < 3; i++)
            terrainPool.add(TerrainType.BUKIT);
        for (int i = 0; i < 3; i++)
            terrainPool.add(TerrainType.GUNUNG);
        // total: 18
        // remainder: 1
        terrainPool.add(TerrainType.GURUN);

        List<Integer> numberPool = new ArrayList<>();
        /**
         * 2 12 : 1
         * 7 : none
         * 3-6, 8-11: 2
         */
        int[] standardNumbers = { 2, 3, 3, 4, 4, 5, 5, 6, 6, 8, 8, 9, 9, 10, 10, 11, 11, 12 };
        for (int num : standardNumbers) {
            numberPool.add(num);
        }

        Collections.shuffle(terrainPool);
        Collections.shuffle(numberPool);

        int numberIndex = 0;
        int terrainIndex = 0;

        for (int[] coord : VALID_TILES) {
            String key = tKey(coord[0], coord[1]);
            Tile tile = tiles.get(key);

            if (tile != null) {
                TerrainType assignedType = terrainPool.get(terrainIndex++);
                tile.setType(assignedType);

                if (assignedType == TerrainType.GURUN) {
                    tile.setNumber(0);
                    tile.setNimonUngu(true);
                } else {
                    tile.setNumber(numberPool.get(numberIndex++));
                    tile.setNimonUngu(false);
                }
            }
        }
    }

    /**
     * Initializes harbors on coastal vertices
     */
    private void initHarbor(){
        // Harbor 1 (GENERAL 3:1) - Top-Left (North-West slanted edge of tile 0,2)
        harbors.add(new Harbor(
                Harbor.HarborType.GENERAL,
                vertices.get("0,2,TOP"),
                vertices.get("-1,3,BOTTOM")
        ));

        // Harbor 2 (GENERAL 3:1) - Top-Right (North-West slanted edge of tile 2,2)
        harbors.add(new Harbor(
                Harbor.HarborType.GENERAL,
                vertices.get("2,2,TOP"),
                vertices.get("1,3,BOTTOM")
        ));

        // Harbor 3 (PISANG 2:1) - Upper-Right (North-East slanted edge of tile 2,2)
        harbors.add(new Harbor(
                Harbor.HarborType.PISANG,
                vertices.get("2,2,TOP"),
                vertices.get("2,3,BOTTOM")
        ));

        // Harbor 4 (BIJIH 2:1) - Middle-Right (North-East slanted edge of tile 3,1)
        harbors.add(new Harbor(
                Harbor.HarborType.BIJIH,
                vertices.get("3,1,TOP"),
                vertices.get("3,2,BOTTOM")
        ));

        // Harbor 5 (BATU_BATA 2:1) - Bottom-Right (South-East slanted edge of tile 4,-1)
        harbors.add(new Harbor(
                Harbor.HarborType.BATU_BATA,
                vertices.get("4,-1,BOTTOM"),
                vertices.get("5,-2,TOP")
        ));

        // Harbor 6 (GENERAL 3:1) - Bottom (South-West slanted edge of tile 3,-2)
        harbors.add(new Harbor(
                Harbor.HarborType.GENERAL,
                vertices.get("3,-2,BOTTOM"),
                vertices.get("3,-3,TOP")
        ));

        // Harbor 7 (GANDUM 2:1) - Bottom-Left (South-West slanted edge of tile 2,-2)
        harbors.add(new Harbor(
                Harbor.HarborType.GANDUM,
                vertices.get("2,-2,BOTTOM"),
                vertices.get("2,-3,TOP")
        ));

        // Harbor 8 (KAYU 2:1) - Middle-Left (South-West slanted edge of tile 1,-1)
        harbors.add(new Harbor(
                Harbor.HarborType.KAYU,
                vertices.get("1,-1,BOTTOM"),
                vertices.get("1,-2,TOP")
        ));

        // Harbor 9 (GENERAL 3:1) - Far-Left (North-West slanted edge of tile 0,1)
        harbors.add(new Harbor(
                Harbor.HarborType.GENERAL,
                vertices.get("0,1,TOP"),
                vertices.get("-1,2,BOTTOM")
        ));
    }

    /**
     * Links a tile to a vertex
     * 
     * @param t tile to link
     * @param v vertex to link
     */
    private void linkTileVertex(Tile t, Vertex v) {
        t.linkTileVertex(v);
    }

    /**
     * Distributes resources to all Players with a Structure bordering Tiles with
     * number roll
     * 
     * @param roll the dice value to match
     */
    public void processDiceRoll(int roll) {
        for (Tile tile : tiles.values()) {
            if (tile.getNumber() != roll)
                continue;
            if (tile.hasNimonUngu())
                continue;

            for (Vertex v : tile.getAdjacentVertices()) {
                if (!v.isEmpty()) {
                    v.getStructure().giveResources(tile.getType());
                }
            }
        }
    }

    /**
     * Moves Nimon Ungu from its current tile to a target tile
     * 
     * @param targetTileKey key of the target tile
     * @return true if move was successful, false if target tile not found
     * @throws IllegalStateException if no tile currently has Nimon Ungu
     */
    public boolean moveNimonUngu(String targetTileKey) {
        Tile originTile = null;
        for (Tile tile : tiles.values()) {
            if (tile.hasNimonUngu()) {
                originTile = tile;
                break;
            }
        }

        if (originTile == null) {
            throw new IllegalStateException("Origin Tile Not Found");
        }

        originTile.setNimonUngu(false);

        Tile targetTile = tiles.get(targetTileKey);
        if (targetTile != null) {
            targetTile.setNimonUngu(true);
            return true;
        }
        return false;
    }

    /**
     * Helpers
     */

    /**
     * Gets edge or create if null
     * 
     * @param x coordX of vertex
     * @param y coordY of vertex
     * @param o orientation of vertex
     * @return
     */
    private Vertex getOrCreateVertex(int x, int y, Vertex.Orientation o) {
        return vertices.computeIfAbsent(vKey(x, y, o), k -> new Vertex(k, o));
    }

    /**
     * Gets edge or create if null
     * 
     * @param x cordX of edge
     * @param y coordY of edge
     * @param o orientation of edge
     * @return
     */
    private Edge getOrCreateEdge(int x, int y, Edge.Orientation o) {
        return edges.computeIfAbsent(eKey(x, y, o), k -> new Edge(k, o));
    }

    /**
     * Adds vertex or edge if null
     * 
     * @param list list of edge/vertex
     * @param item
     * @param <T>
     */
    @SuppressWarnings("unused")
    private <T> void addIfAbsent(List<T> list, T item) {
        if (item != null && !list.contains(item))
            list.add(item);
    }

    /**
     * returns string key of a tile
     * 
     * @param x coordX
     * @param y coordY
     * @return
     */
    private String tKey(int x, int y) {
        return x + "," + y;
    }

    /**
     * returns string key of vertex
     * 
     * @param x coordX
     * @param y coordY
     * @param o orientation
     * @return map string key
     */
    private String vKey(int x, int y, Vertex.Orientation o) {
        return x + "," + y + "," + o.name();
    }

    /**
     * returns string key of edge
     * 
     * @param x coordX
     * @param y coordY
     * @param o orientation
     * @return map string key
     */
    private String eKey(int x, int y, Edge.Orientation o) {
        return x + "," + y + "," + o.name();
    }

    /**
     * Getter for tile
     * 
     * @param key map key
     * @return tile
     */
    public Tile getTile(String key) {
        return tiles.get(key);
    }

    /**
     * Getter for vertex
     * 
     * @param id vertex id
     * @return vertex
     */

    public Vertex getVertex(String id) {
        return vertices.get(id);
    }

    /**
     * Getter for edge
     * 
     * @param id edge id
     * @return edge
     */
    public Edge getEdge(String id) {
        return edges.get(id);
    }

    /**
     * Getter for list of tile
     * 
     * @return map of tile
     */
    public Map<String, Tile> getTiles() {
        return Collections.unmodifiableMap(tiles);
    }

    /**
     * Getter for list of vertex
     * 
     * @return map of vertex
     */

    public Map<String, Vertex> getVertices() {
        return Collections.unmodifiableMap(vertices);
    }

    /**
     * Getter for list of edge
     * 
     * @return map of edges
     */
    public Map<String, Edge>   getEdges()    { return Collections.unmodifiableMap(edges); }

    /**
     * Getter for list of harbors
     * @return unmodifiable list of harbors
     */
    public List<Harbor> getHarbors() {
        return Collections.unmodifiableList(harbors);
    }

    /**
     * Wires edges to its adjacent edge
     * 
     * @param e  edge
     * @param v0 vertex 1 wiring source
     * @param v1 vertex 2 wiring target
     */
    private void wireEdge(Edge e, Vertex v0, Vertex v1) {
        if (e.v0 == null)
            e.v0 = v0;
        if (e.v1 == null)
            e.v1 = v1;

        // Wire vertex dependencies
        v0.addAdjacentEdge(e);
        v1.addAdjacentEdge(e);
        v0.addAdjacentVertex(v1);
        v1.addAdjacentVertex(v0);

        // Wire edge dependencies
        e.addAdjacentVertex(v0);
        e.addAdjacentVertex(v1);
    }

    /**
     * Finds the key of the first tile matching a given terrain type
     * 
     * @param type terrain type to search for
     * @return tile key string, or null if not found
     */
    public String getTileByTerrainType(TerrainType type) {
        for (Map.Entry<String, Tile> entry : tiles.entrySet()) {
            if (entry.getValue().getType() == type) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Prints details of the board graph and harbors to verify structure
     * correctness.
     * 
     * @return Formatted string representation of the graph
     */
    public String printGraph() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TILES ===\n");
        List<String> sortedTileKeys = new ArrayList<>(tiles.keySet());
        Collections.sort(sortedTileKeys);
        for (String key : sortedTileKeys) {
            Tile tile = tiles.get(key);
            sb.append(String.format("Tile [%s]: Type=%s, Number=%d, NimonUngu=%b\n",
                    key, tile.getType(), tile.getNumber(), tile.hasNimonUngu()));
        }

        sb.append("\n=== HARBORS ===\n");
        for (int i = 0; i < harbors.size(); i++) {
            Harbor harbor = harbors.get(i);
            Vertex v0 = harbor.getV0();
            Vertex v1 = harbor.getV1();
            sb.append(String.format("Harbor %d: Type=%s, Vertex0=%s (isCoastal=%b), Vertex1=%s (isCoastal=%b)\n",
                    i + 1,
                    harbor.getType(),
                    v0 != null ? v0.getId() : "null",
                    v0 != null && v0.isCoastal(),
                    v1 != null ? v1.getId() : "null",
                    v1 != null && v1.isCoastal()));
        }

        sb.append("\n=== VERTICES ===\n");
        List<String> sortedVertexKeys = new ArrayList<>(vertices.keySet());
        Collections.sort(sortedVertexKeys);
        for (String key : sortedVertexKeys) {
            Vertex v = vertices.get(key);
            List<String> adjTileKeys = new ArrayList<>();
            for (Tile t : v.getAdjacentTiles()) {
                adjTileKeys.add(t.getGridX() + "," + t.getGridY());
            }
            Collections.sort(adjTileKeys);

            List<String> adjVertexKeys = new ArrayList<>();
            for (Vertex av : v.getAdjacentVertices()) {
                adjVertexKeys.add(av.getId());
            }
            Collections.sort(adjVertexKeys);

            List<String> adjEdgeKeys = new ArrayList<>();
            for (Edge ae : v.getAdjacentEdges()) {
                adjEdgeKeys.add(ae.getId());
            }
            Collections.sort(adjEdgeKeys);

            sb.append(String.format("Vertex [%s]: isCoastal=%b, Tiles=%s, AdjVertices=%s, AdjEdges=%s\n",
                    key, v.isCoastal(), adjTileKeys, adjVertexKeys, adjEdgeKeys));
        }

        String output = sb.toString();
        System.out.print(output);
        return output;
    }
}