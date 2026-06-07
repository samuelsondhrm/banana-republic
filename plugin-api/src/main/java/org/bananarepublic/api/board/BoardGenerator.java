package org.bananarepublic.api.board;

import java.util.Collection;
import java.util.List;

import org.bananarepublic.api.domain.Harbor;

/**
 * BoardGenerator represents the Board generator interface.
 */
public interface BoardGenerator {
    /**
     * Generate tiles.
     *
     * @return the generate tiles value
     */
    Collection<Tile> generateTiles();

    /**
     * Generate harbors.
     *
     * @return the generate harbors value
     */
    List<Harbor> generateHarbors();
}
