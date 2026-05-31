package org.bananarepublic.core.board;

import java.util.Collection;
import java.util.List;

public interface BoardGenerator {
    Collection<Tile> generateTiles();

    List<Harbor> generateHarbors();
}
