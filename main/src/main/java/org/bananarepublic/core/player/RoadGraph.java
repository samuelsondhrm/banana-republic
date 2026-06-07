package org.bananarepublic.core.player;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.Player;

/**
 * RoadGraph represents the Road graph class.
 */
public class RoadGraph {
    /**
     * The board.
     */
    private Board board;
    /**
     * The adjacency list.
     */
    private Map<Vertex, List<Vertex>> adjacencyList;
    /**
     * The player roads.
     */
    private List<Edge> playerRoads;

    /**
     * Constructs a new RoadGraph.
     *
     * @param board the board
     */
    public RoadGraph(Board board) {
        this.board = board;
        adjacencyList = new HashMap<>();
        playerRoads = new ArrayList<>();
    }

    /**
     * Add.
     *
     * @param edge the edge
     */
    void add(Edge edge) {
        playerRoads.add(edge);
        List<Vertex> endpoints = board.getEndpoints(edge);
        Vertex v1 = endpoints.get(0);
        Vertex v2 = endpoints.get(1);
        adjacencyList.computeIfAbsent(v1, k -> new java.util.ArrayList<>()).add(v2);
        adjacencyList.computeIfAbsent(v2, k -> new java.util.ArrayList<>()).add(v1);
    }

    /**
     * Computes the longest road length for the given player using DFS.
     * Vertices that have a structure owned by another player act as blockers
     * (the traversal does not pass through them).
     *
     * @param owner the player whose road network is being measured
     * @return the longest continuous road path of unique edges
     */
    public int getRoadLength(Player owner) {
        int maxLength = 0;
        for (Vertex startVertex : board.getVertices()) {
            boolean hasPlayerRoad = false;
            for (Edge edge : board.getAdjacentEdges(startVertex)) {
                if (owner.equals(edge.getRoadOwner())) {
                    hasPlayerRoad = true;
                    break;
                }
            }
            if (!hasPlayerRoad)
                continue;

            int length = dfsMaxRoadLength(startVertex, owner, new HashSet<>());
            if (length > maxLength) {
                maxLength = length;
            }
        }
        return maxLength;
    }

    /**
     * Dfs max road length.
     *
     * @param current      the current
     * @param owner        the owner
     * @param visitedEdges the visited edges
     * @return the dfs max road length value
     */
    private int dfsMaxRoadLength(Vertex current, Player owner, Set<Edge> visitedEdges) {
        if (isBlockedByOther(current, owner)) {
            return 0;
        }

        int maxBranchLength = 0;
        for (Edge edge : board.getAdjacentEdges(current)) {
            if (owner.equals(edge.getRoadOwner()) && !visitedEdges.contains(edge)) {
                List<Vertex> endpoints = board.getEndpoints(edge);
                Vertex neighbor = endpoints.get(0).equals(current) ? endpoints.get(1) : endpoints.get(0);

                visitedEdges.add(edge);
                int branchLength = 1 + dfsMaxRoadLength(neighbor, owner, visitedEdges);
                if (branchLength > maxBranchLength) {
                    maxBranchLength = branchLength;
                }
                visitedEdges.remove(edge);
            }
        }

        return maxBranchLength;
    }

    /**
     * Returns true if the vertex has a structure owned by a player other than
     * {@code owner}.
     *
     * @param vertex the vertex to inspect
     * @param owner  the road owner whose route is being evaluated
     * @return {@code true} when another player's structure blocks the route
     */
    private boolean isBlockedByOther(Vertex vertex, Player owner) {
        if (vertex.getStructure() == null)
            return false;

        Player structureOwner = vertex.getStructure().getOwner();
        return structureOwner != null && !structureOwner.equals(owner);
    }

    /**
     * Gets the player roads.
     *
     * @return the get player roads value
     */
    public Collection<Edge> getPlayerRoads() {
        return Collections.unmodifiableList(playerRoads);
    }
}
