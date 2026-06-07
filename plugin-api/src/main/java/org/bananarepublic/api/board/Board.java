package org.bananarepublic.api.board;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.bananarepublic.api.domain.Harbor;

/**
 * Board represents the Board interface.
 */
public interface Board {
    /**
     * Gets the purple nimon position.
     *
     * @return the get purple nimon position value
     */
    public Hex getPurpleNimonPosition();

    /**
     * Gets the tile.
     *
     * @param coordinate the coordinate
     * @return the get tile value
     */
    public Optional<Tile> getTile(Hex coordinate);

    /**
     * Gets the tiles.
     *
     * @return the get tiles value
     */
    public Collection<Tile> getTiles();

    /**
     * Gets the vertices.
     *
     * @param tile the tile
     * @return the get vertices value
     */
    public List<Vertex> getVertices(Tile tile);

    /**
     * Gets the edges.
     *
     * @param tile the tile
     * @return the get edges value
     */
    public List<Edge> getEdges(Tile tile);

    /**
     * Gets the vertex.
     *
     * @param position the position
     * @return the get vertex value
     */
    public Optional<Vertex> getVertex(VertexPos position);

    /**
     * Gets the vertices.
     *
     * @return the get vertices value
     */
    public Collection<Vertex> getVertices();

    /**
     * Gets the adjacent edges.
     *
     * @param vertex the vertex
     * @return the get adjacent edges value
     */
    public List<Edge> getAdjacentEdges(Vertex vertex);

    /**
     * Gets the adjacent edges.
     *
     * @param edge the edge
     * @return the get adjacent edges value
     */
    public List<Edge> getAdjacentEdges(Edge edge);

    /**
     * Gets the adjacent vertices.
     *
     * @param vertex the vertex
     * @return the get adjacent vertices value
     */
    public List<Vertex> getAdjacentVertices(Vertex vertex);

    /**
     * Gets the adjacent tiles.
     *
     * @param vertex the vertex
     * @return the get adjacent tiles value
     */
    public List<Tile> getAdjacentTiles(Vertex vertex);

    /**
     * Gets the edge.
     *
     * @param position the position
     * @return the get edge value
     */
    public Optional<Edge> getEdge(EdgePos position);

    /**
     * Gets the edges.
     *
     * @return the get edges value
     */
    public Collection<Edge> getEdges();

    /**
     * Gets the endpoints.
     *
     * @param edge the edge
     * @return the get endpoints value
     */
    public List<Vertex> getEndpoints(Edge edge);

    /**
     * Gets the adjacent tiles.
     *
     * @param edge the edge
     * @return the get adjacent tiles value
     */
    public List<Tile> getAdjacentTiles(Edge edge);

    /**
     * Gets the harbors.
     *
     * @return the get harbors value
     */
    public List<Harbor> getHarbors();
}
