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
    ObjectProperty<BoardInteractionMode> interactionModeProperty();

    void cancelInteraction();

    IntegerProperty currentPlayerIdProperty();

    boolean canPlacePostAt(Vertex vertex);

    boolean canPlaceLabAt(Vertex vertex);

    boolean canPlaceRoadAt(Edge edge);

    void buildPost(String vertexId);

    void buildLab(String vertexId);

    void buildRoad(String startVertexId, String endVertexId);

    void moveRobber(Tile tile);
}
