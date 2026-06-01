package org.bananarepublic.api.model;

import org.bananarepublic.api.board.EdgePos;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.VertexPos;

public interface BoardMediator {
    VertexPos promptInitialStructurePlacement(Player player);

    EdgePos promptInitialRoadPlacement(Player player);

    VertexPos promptStructurePlacement(Player player);

    EdgePos promptRoadPlacement(Player player);

    Hex promptRobberPlacement(Player player);
}
