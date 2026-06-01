package org.bananarepublic.core.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.model.Player;

public class RoadGraph {
    private Board board;
    private Map<Vertex, List<Vertex>> adjacencyList;
    private List<Edge> playerRoads;

    public RoadGraph(Board board) {
        this.board = board;
        adjacencyList = new HashMap<>();
        playerRoads = new ArrayList<>();
    }

    void add(Edge edge) {
        playerRoads.add(edge);
        List<Vertex> endpoints = board.getEndpoints(edge);
        Vertex v1 = endpoints.get(0);
        Vertex v2 = endpoints.get(1);
        adjacencyList.computeIfAbsent(v1, k -> new java.util.ArrayList<>()).add(v2);
        adjacencyList.computeIfAbsent(v2, k -> new java.util.ArrayList<>()).add(v1);
    }

    /**
     * Computes the diameter of the road graph for the given player using BFS.
     * Vertices that have a structure owned by another player act as blockers
     * (the traversal does not pass through them).
     *
     * @param owner the player whose road network is being measured
     * @return the diameter (longest shortest path) of the connected road network
     */
    public int getDiameter(Player owner) {
        int diameter = 0;

        for (Vertex source : adjacencyList.keySet()) {
            if (isBlockedByOther(source, owner))
                continue;

            Map<Vertex, Integer> dist = bfs(source, owner);

            for (int d : dist.values()) {
                if (d > diameter)
                    diameter = d;
            }
        }
        return diameter;
    }

    /**
     * BFS from source, skipping vertices whose structure is owned by another
     * player.
     */
    private Map<Vertex, Integer> bfs(Vertex source, Player owner) {
        Map<Vertex, Integer> dist = new HashMap<>();
        Queue<Vertex> queue = new ArrayDeque<>();

        dist.put(source, 0);
        queue.add(source);

        while (!queue.isEmpty()) {
            Vertex current = queue.poll();
            int currentDist = dist.get(current);

            List<Vertex> neighbors = adjacencyList.getOrDefault(current, List.of());
            for (Vertex neighbor : neighbors) {
                if (dist.containsKey(neighbor))
                    continue;
                if (isBlockedByOther(neighbor, owner))
                    continue;

                dist.put(neighbor, currentDist + 1);
                queue.add(neighbor);
            }
        }

        return dist;
    }

    /**
     * Returns true if the vertex has a structure owned by a player other than
     * {@code owner}.
     */
    private boolean isBlockedByOther(Vertex vertex, Player owner) {
        if (vertex.getStructure() == null)
            return false;

        Player structureOwner = vertex.getStructure().getOwner();
        return structureOwner != null && !structureOwner.equals(owner);
    }

    public Collection<Edge> getPlayerRoads() {
        return Collections.unmodifiableList(playerRoads);
    }
}
