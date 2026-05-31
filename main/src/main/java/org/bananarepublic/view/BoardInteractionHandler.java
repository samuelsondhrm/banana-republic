package org.bananarepublic.view;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import org.bananarepublic.core.board.Edge;
import org.bananarepublic.core.board.Vertex;
import org.bananarepublic.viewmodel.BoardInteractionMode;

/**
 * Abstraction for board interaction, decoupling BoardRenderer from GameViewModel.
 * Follows Dependency Inversion Principle.
 */
public interface BoardInteractionHandler {
    ObjectProperty<BoardInteractionMode> interactionModeProperty();
    IntegerProperty currentPlayerIdProperty();

    boolean canPlacePostAt(Vertex vertex);
    boolean canPlaceLabAt(Vertex vertex);
    boolean canPlaceRoadAt(Edge edge);

    void buildPost(String vertexId);
    void buildLab(String vertexId);
    void buildRoad(String startVertexId, String endVertexId);
    void moveRobber(org.bananarepublic.core.board.Tile tile);
}
