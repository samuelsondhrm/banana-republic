package org.bananarepublic.api.game;

import java.util.Optional;
import org.bananarepublic.api.model.Player;

public interface Achievement {
    Optional<Player> getLongestRoadHolder();

    Optional<Player> getLargestArmyHolder();

    void updateAchievements();
}
