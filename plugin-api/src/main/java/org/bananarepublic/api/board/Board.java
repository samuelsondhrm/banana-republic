package org.bananarepublic.api.board;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.bananarepublic.api.domain.Harbor;

public interface Board {
    public Hex getPurpleNimonPosition();

    public Optional<Tile> getTile(Hex coordinate);

    public Collection<Tile> getTiles();

    public List<Vertex> getVertices(Tile tile);

    public List<Edge> getEdges(Tile tile);

    public Optional<Vertex> getVertex(VertexPos position);

    public Collection<Vertex> getVertices();

    public List<Edge> getAdjacentEdges(Vertex vertex);

    public List<Edge> getAdjacentEdges(Edge edge);

    public List<Vertex> getAdjacentVertices(Vertex vertex);

    public List<Tile> getAdjacentTiles(Vertex vertex);

    public Optional<Edge> getEdge(EdgePos position);

    public Collection<Edge> getEdges();

    public List<Vertex> getEndpoints(Edge edge);

    public List<Tile> getAdjacentTiles(Edge edge);

    public List<Harbor> getHarbors();
}
