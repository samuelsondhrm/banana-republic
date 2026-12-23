package org.bananarepublic.ui.view;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;

import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.ui.viewmodel.BoardInteractionMode;

/**
 * Abstraction for board interaction, decoupling BoardRenderer from
 * GameViewModel.
 * Follows Dependency Inversion Principle.
 */
public interface BoardInteractionHandler {
    /**
     * Interaction mode property.
     *
     * @return the interaction mode property value
     */
    ObjectProperty<BoardInteractionMode> interactionModeProperty();

    /**
     * Cancel interaction.
     */
    void cancelInteraction();

    /**
     * Current player id property.
     *
     * @return the current player id property value
     */
    IntegerProperty currentPlayerIdProperty();

    /**
     * Can place post at.
     *
     * @param vertex the vertex
     * @return the can place post at value
     */
    boolean canPlacePostAt(Vertex vertex);

    /**
     * Can place lab at.
     *
     * @param vertex the vertex
     * @return the can place lab at value
     */
    boolean canPlaceLabAt(Vertex vertex);

    /**
     * Can place road at.
     *
     * @param edge the edge
     * @return the can place road at value
     */
    boolean canPlaceRoadAt(Edge edge);

    /**
     * Build post.
     *
     * @param vertexId the vertex id
     */
    void buildPost(String vertexId);

    /**
     * Build lab.
     *
     * @param vertexId the vertex id
     */
    void buildLab(String vertexId);

    /**
     * Build road.
     *
     * @param startVertexId the start vertex id
     * @param endVertexId   the end vertex id
     */
    void buildRoad(String startVertexId, String endVertexId);

    /**
     * Build free road (Road Building card).
     *
     * @param startVertexId the start vertex id
     * @param endVertexId   the end vertex id
     */
    void buildFreeRoad(String startVertexId, String endVertexId);

    /**
     * Move robber.
     *
     * @param tile the tile
     */
    void moveRobber(Tile tile);
}
