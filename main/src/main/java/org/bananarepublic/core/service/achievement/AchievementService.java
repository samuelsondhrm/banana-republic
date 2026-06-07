package org.bananarepublic.core.service.achievement;

import java.util.Optional;

import org.bananarepublic.api.domain.Player;

/**
 * AchievementService represents the Achievement service interface.
 */
public interface AchievementService {
    /**
     * Gets the longest road holder.
     *
     * @return the get longest road holder value
     */
    Optional<Player> getLongestRoadHolder();

    /**
     * Gets the largest army holder.
     *
     * @return the get largest army holder value
     */
    Optional<Player> getLargestArmyHolder();

    /**
     * Update achievements.
     */
    void updateAchievements();
}
