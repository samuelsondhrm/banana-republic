package org.bananarepublic.api.board;

import java.util.Collection;
import java.util.List;

import org.bananarepublic.api.model.Harbor;

public interface BoardGenerator {
    Collection<Tile> generateTiles();

    List<Harbor> generateHarbors();
}
