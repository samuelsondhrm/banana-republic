package org.bananarepublic.core.service.achievement;

import java.util.Optional;

import org.bananarepublic.api.domain.Player;

public interface AchievementService {
    Optional<Player> getLongestRoadHolder();

    Optional<Player> getLargestArmyHolder();

    void updateAchievements();
}
