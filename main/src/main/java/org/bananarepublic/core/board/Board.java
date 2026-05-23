package org.bananarepublic.core.board;

import org.bananarepublic.core.game.Player;

import java.util.*;

/**
 * Board represents the board containing grids
 */
public class Board {


    private static final int[][] VALID_TILES = {
            {0,2}, {1,2}, {2,2},           // Row 0 (y=2): 3 tiles
            {0,1}, {1,1}, {2,1}, {3,1},       // Row 1 (y=1): 4 tiles
            {0,0}, {1,0}, {2,0}, {3,0}, {4,0},   // Row 2 (y=0): 5 tiles
            {1,-1}, {2,-1}, {3,-1}, {4,-1},   // Row 3 (y=-1): 4 tiles
            {2,-2}, {3,-2}, {4,-2}         // Row 4 (y=-2): 3 tiles
    };
    private final Map<String, Tile>   tiles    = new HashMap<>();
    private final Map<String, Vertex> vertices = new HashMap<>();
    private final Map<String, Edge>   edges    = new HashMap<>();
    private final List<Harbor> harbors = new ArrayList<>();

    /**
     * Initialization
     */
    public Board() {
        buildGraph();
        initTerrain();
//        initHarbor();
    }

    public void buildGraph(){
        for (int[] coord : VALID_TILES){
            int x = coord[0];
            int y = coord[1];

            String tileKey = tKey(x, y);

            Tile tile = new Tile(x, y);
            tiles.put(tileKey, tile);

            Vertex vNorth = getOrCreateVertex(x, y, Vertex.Orientation.TOP);
            Vertex vSouth = getOrCreateVertex(x, y, Vertex.Orientation.BOTTOM);

            Vertex vNorthWest = getOrCreateVertex(x, y - 1, Vertex.Orientation.BOTTOM);
            Vertex vNorthEast = getOrCreateVertex(x + 1, y - 1, Vertex.Orientation.BOTTOM);

            Vertex vSouthWest = getOrCreateVertex(x - 1, y + 1, Vertex.Orientation.TOP);
            Vertex vSouthEast = getOrCreateVertex(x, y + 1, Vertex.Orientation.TOP);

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

            Edge eTopLeft  = getOrCreateEdge(x, y, Edge.Orientation.TOP_LEFT);
            Edge eTopRight = getOrCreateEdge(x, y, Edge.Orientation.TOP_RIGHT);
            Edge eRight    = getOrCreateEdge(x, y, Edge.Orientation.RIGHT);

            Edge eBottomLeft  = getOrCreateEdge(x - 1, y + 1, Edge.Orientation.TOP_RIGHT);
            Edge eBottomRight = getOrCreateEdge(x, y + 1, Edge.Orientation.TOP_LEFT);
            Edge eLeft        = getOrCreateEdge(x - 1, y, Edge.Orientation.RIGHT);

            tile.addEdge(eTopLeft);
            tile.addEdge(eTopRight);
            tile.addEdge(eRight);
            tile.addEdge(eBottomLeft);
            tile.addEdge(eBottomRight);
            tile.addEdge(eLeft);
            wireEdge(eTopLeft,     vNorthWest, vNorth);
            wireEdge(eTopRight,    vNorth,     vNorthEast);
            wireEdge(eRight,       vNorthEast, vSouthEast);
            wireEdge(eBottomRight, vSouth,     vSouthEast);
            wireEdge(eBottomLeft,  vSouthWest, vSouth);
            wireEdge(eLeft,        vNorthWest, vSouthWest);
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
    private void initTerrain(){
        List<TerrainType> terrainPool = new ArrayList<>();
        for (int i = 0; i < 4; i++) terrainPool.add(TerrainType.HUTAN);
        for (int i = 0; i < 4; i++) terrainPool.add(TerrainType.LADANG);
        for (int i = 0; i < 4; i++) terrainPool.add(TerrainType.KEBUN_PISANG);
        for (int i = 0; i < 3; i++) terrainPool.add(TerrainType.BUKIT);
        for (int i = 0; i < 3; i++) terrainPool.add(TerrainType.GUNUNG);
        // total: 18
        // remainder: 1
        terrainPool.add(TerrainType.GURUN);

        List<Integer> numberPool = new ArrayList<>();
        /**
         * 2 12 : 1
         * 7 : none
         * 3-6, 8-11: 2
         */
        int[] standardNumbers = {2, 3, 3, 4, 4, 5, 5, 6, 6, 8, 8, 9, 9, 10, 10, 11, 11, 12};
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

    private void initHarbor(){
        /**
         *     private static final int[][] VALID_TILES = {
         *             {0,2}, {1,2}, {2,2},           // Row 0 (y=2): 3 tiles
         *             {0,1}, {1,1}, {2,1}, {3,1},       // Row 1 (y=1): 4 tiles
         *             {0,0}, {1,0}, {2,0}, {3,0}, {4,0},   // Row 2 (y=0): 5 tiles
         *             {1,-1}, {2,-1}, {3,-1}, {4,-1},   // Row 3 (y=-1): 4 tiles
         *             {2,-2}, {3,-2}, {4,-2}         // Row 4 (y=-2): 3 tiles
         *     };
         */
        harbors.add(new Harbor(
                Harbor.HarborType.GENERAL,
                vertices.get("0,1,BOTTOM"),
                vertices.get("0,2,TOP")
        ));

        harbors.add(new Harbor(
                Harbor.HarborType.GANDUM,
                vertices.get("1,2,TOP"),
                vertices.get("2,1,BOTTOM")
        ));

        harbors.add(new Harbor(
                Harbor.HarborType.BIJIH,
                vertices.get("3,1,BOTTOM"),
                vertices.get("2,3,TOP")
        ));

        harbors.add(new Harbor(
                Harbor.HarborType.BATU_BATA,
                vertices.get("4,0,TOP"),
                vertices.get("4,-1,BOTTOM")
        ));

        harbors.add(new Harbor(
                Harbor.HarborType.GENERAL,
                vertices.get("0,0,TOP"),
                vertices.get("1,-2,BOTTOM")
        ));

        harbors.add(new Harbor(
                Harbor.HarborType.KAYU,
                vertices.get("-1,2,TOP"),
                vertices.get("0,0,BOTTOM")
        ));


        harbors.add(new Harbor(
                Harbor.HarborType.PISANG,
                vertices.get("1,-1,TOP"),
                vertices.get("2,-2,BOTTOM")
        ));

        harbors.add(new Harbor(
                Harbor.HarborType.GENERAL,
                vertices.get("4,1,TOP"),
                vertices.get("5,-1,BOTTOM")
        ));

        harbors.add(new Harbor(
                Harbor.HarborType.GENERAL,
                vertices.get("3,-1,TOP"),
                vertices.get("4,-2,BOTTOM")
        ));

    }

    private void linkTileVertex(Tile t, Vertex v){
        t.linkTileVertex(v);
    }

    /**
     * Rules
     */
    /**
     * Distributes resources to all Players with a Structure bordering Tiles with number roll
     * @param roll the value of the Tile
     */
    public void processDiceRoll(int roll){
        for (Tile tile : tiles.values()){
            if (tile.getNumber() != roll) continue;
            if (tile.hasNimonUngu()) continue;

            for (Vertex v : tile.getAdjacentVertices()){
                if(!v.isEmpty()){
                    v.getStructure().giveResources(tile.getType());
                }
            }
        }
    }



    /**
     * Helpers
     */

    /**
     * Gets edge or create if null
     * @param x coordX of vertex
     * @param y coordY of vertex
     * @param o orientation of vertex
     * @return
     */
    private Vertex getOrCreateVertex(int x, int y, Vertex.Orientation o){
        return vertices.computeIfAbsent(vKey(x, y, o), k -> new Vertex(k, o));
    }

    /**
     * Gets edge or create if null
     * @param x cordX of edge
     * @param y coordY of edge
     * @param o orientation of edge
     * @return
     */
    private Edge getOrCreateEdge(int x, int y, Edge.Orientation o){
        return edges.computeIfAbsent(eKey(x, y, o), k -> new Edge(k, o));
    }

    /**
     * Adds vertex or edge if null
     * @param list list of edge/vertex
     * @param item
     * @param <T>
     */
    private <T> void addIfAbsent(List<T> list, T item){
        if (item != null && !list.contains(item)) list.add(item);
    }

    /**
     * returns string key of a tile
     * @param x coordX
     * @param y coordY
     * @return
     */
    private String tKey(int x, int y) {
        return x + "," + y;
    }

    /**
     * returns string key of vertex
     * @param x coordX
     * @param y coordY
     * @param o orientation
     * @return map string key
     */
    private String vKey(int x, int y, Vertex.Orientation o){
        return x + "," + y + "," + o.name();
    }
    /**
     * returns string key of edge
     * @param x coordX
     * @param y coordY
     * @param o orientation
     * @return map string key
     */
    private String eKey(int x, int y, Edge.Orientation o){
        return x + "," + y + "," + o.name();
    }

    /**
     * Getter for tile
     * @param key map key
     * @return tile
     */
    public Tile getTile(String key)   { return tiles.get(key); }

    /**
     * Getter for vertex
     * @param id vertex id
     * @return vertex
     */

    public Vertex getVertex(String id)  { return vertices.get(id); }
    /**
     * Getter for edge
     * @param id edge id
     * @return edge
     */
    public Edge getEdge(String id)    { return edges.get(id); }

    /**
     * Getter for list of tile
     * @return map of tile
     */
    public Map<String, Tile>   getTiles()    { return Collections.unmodifiableMap(tiles); }
    /**
     * Getter for list of vertex
     * @return  map of vertex
     */

    public Map<String, Vertex> getVertices() { return Collections.unmodifiableMap(vertices); }

    /**
     * Getter for list of edge
     * @return map of edges
     */
    public Map<String, Edge>   getEdges()    { return Collections.unmodifiableMap(edges); }

    /**
     * Wires edges to its adjacent edge
     * @param e edge
     * @param v0 vertex 1 wiring source
     * @param v1 vertex 2 wiring target
     */
    private void wireEdge(Edge e, Vertex v0, Vertex v1) {
        if (e.v0 == null) e.v0 = v0;
        if (e.v1 == null) e.v1 = v1;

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
     * Prints a complete structural overview of the graph map to the console.
     */
    public void printGraphStructure() {

        for (int[] coord : VALID_TILES) {
            int x = coord[0];
            int y = coord[1];
            String key = tKey(x, y);
            Tile tile = tiles.get(key);

            if (tile == null) continue;

            System.out.printf("TILE [%d,%d] (Type: %s, Number: %d)\n",
                    tile.getGridX(), tile.getGridY(), tile.getType(), tile.getNumber());

            System.out.print("  ├── Vertices (" + tile.getAdjacentVertices().size() + "): ");
            for (int i = 0; i < tile.getAdjacentVertices().size(); i++) {
                Vertex v = tile.getAdjacentVertices().get(i);
                System.out.print(v.getId() + (i < tile.getAdjacentVertices().size() - 1 ? " | " : ""));
            }

            System.out.println();

            System.out.println("  └── Edges (" + tile.getAdjacentEdges().size() + "):");
            for (Edge e : tile.getAdjacentEdges()) {
                Vertex[] endpoints = e.endpoints();
                String v0Id = (endpoints[0] != null) ? endpoints[0].getId() : "NULL";
                String v1Id = (endpoints[1] != null) ? endpoints[1].getId() : "NULL";

                System.out.printf("      ├── %-20s Paths: (%s <---> %s)\n",
                        "[" + e.getId() + "]", v0Id, v1Id);
            }
            System.out.println();
        }

        System.out.println("\nvertex");
        for (Map.Entry<String, Vertex> entry : vertices.entrySet()) {
            int tileCount = entry.getValue().getAdjacentTiles().size();
            if (tileCount == 0) {
                System.out.println("BUG at " + entry.getKey());
            } else {
                System.out.println("Coast: " + entry.getKey());
            }
        }

        System.out.printf("Total Map Network Elements -> Tiles: %d | Vertices: %d | Edges: %d\n",
                tiles.size(), vertices.size(), edges.size());

    }
}