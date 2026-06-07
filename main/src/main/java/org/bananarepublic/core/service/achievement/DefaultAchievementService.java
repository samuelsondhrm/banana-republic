package org.bananarepublic.core.service.achievement;

import org.bananarepublic.api.domain.Player;
import org.bananarepublic.core.engine.GameData;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DefaultAchievementService represents the Default achievement service class.
 */
public class DefaultAchievementService implements AchievementService {
    /**
     * The state.
     */
    private final GameData state;
    /**
     * The tracked longest road length.
     */
    private int trackedLongestRoadLength = 0;

    /**
     * Constructs a new DefaultAchievementService.
     *
     * @param state the state
     */
    public DefaultAchievementService(GameData state) {
        this.state = state;
    }

    /**
     * Gets the longest road holder.
     *
     * @return the get longest road holder value
     */
    @Override
    public Optional<Player> getLongestRoadHolder() {
        return Optional.ofNullable(state.getRawLongestRoadHolder());
    }

    /**
     * Gets the largest army holder.
     *
     * @return the get largest army holder value
     */
    @Override
    public Optional<Player> getLargestArmyHolder() {
        return Optional.ofNullable(state.getRawLargestArmyHolder());
    }

    /**
     * Update achievements.
     */
    @Override
    public void updateAchievements() {
        Player longestRoadHolder = state.getRawLongestRoadHolder();
        Player largestArmyHolder = state.getRawLargestArmyHolder();
        if (longestRoadHolder != null && trackedLongestRoadLength == 0) {
            trackedLongestRoadLength = longestRoadHolder.getRoadLength();
        }

        Player newRoadHolder = longestRoadHolder;
        int maxRoadLength = 0;
        for (Player p : state.getPlayers()) {
            if (p.getRoadLength() > maxRoadLength) {
                maxRoadLength = p.getRoadLength();
            }
        }

        if (maxRoadLength < 5) {
            if (longestRoadHolder != null) {
                longestRoadHolder.removeCard(state.getLongestRoadCard());
                state.setRawLongestRoadHolder(null);
            }
            trackedLongestRoadLength = 0;
        } else {
            List<Player> leaders = new ArrayList<>();
            for (Player p : state.getPlayers()) {
                if (p.getRoadLength() == maxRoadLength) {
                    leaders.add(p);
                }
            }

            if (longestRoadHolder == null) {
                if (leaders.size() == 1) {
                    newRoadHolder = leaders.getFirst();
                }
            } else {
                int currentHolderLength = longestRoadHolder.getRoadLength();
                if (currentHolderLength < 5) {
                    if (leaders.size() == 1) {
                        newRoadHolder = leaders.getFirst();
                    } else {
                        newRoadHolder = null;
                    }
                } else if (maxRoadLength > currentHolderLength) {
                    if (leaders.size() == 1) {
                        newRoadHolder = leaders.getFirst();
                    } else {
                        newRoadHolder = null;
                    }
                } else if (currentHolderLength < trackedLongestRoadLength && leaders.size() > 1) {
                    newRoadHolder = null;
                } else {
                    newRoadHolder = longestRoadHolder;
                }
            }

            if (newRoadHolder != longestRoadHolder) {
                if (longestRoadHolder != null) {
                    longestRoadHolder.removeCard(state.getLongestRoadCard());
                }
                state.setRawLongestRoadHolder(newRoadHolder);
                if (newRoadHolder != null) {
                    newRoadHolder.addCard(state.getLongestRoadCard());
                }
            }
            trackedLongestRoadLength = newRoadHolder == null ? 0 : newRoadHolder.getRoadLength();
        }

        Player newArmyHolder = largestArmyHolder;
        int maxArmyCount = 0;
        for (Player p : state.getPlayers()) {
            if (p.getArmyCount() > maxArmyCount) {
                maxArmyCount = p.getArmyCount();
            }
        }

        if (maxArmyCount < 3) {
            if (largestArmyHolder != null) {
                largestArmyHolder.removeCard(state.getLargestArmyCard());
                state.setRawLargestArmyHolder(null);
            }
        } else {
            List<Player> leaders = new ArrayList<>();
            for (Player p : state.getPlayers()) {
                if (p.getArmyCount() == maxArmyCount) {
                    leaders.add(p);
                }
            }

            if (largestArmyHolder == null) {
                if (leaders.size() == 1) {
                    newArmyHolder = leaders.getFirst();
                }
            } else {
                int currentHolderArmy = largestArmyHolder.getArmyCount();
                if (currentHolderArmy < 3) {
                    if (leaders.size() == 1) {
                        newArmyHolder = leaders.getFirst();
                    } else {
                        newArmyHolder = null;
                    }
                } else if (maxArmyCount > currentHolderArmy) {
                    if (leaders.size() == 1) {
                        newArmyHolder = leaders.getFirst();
                    } else {
                        newArmyHolder = null;
                    }
                } else {
                    newArmyHolder = largestArmyHolder;
                }
            }

            if (newArmyHolder != largestArmyHolder) {
                if (largestArmyHolder != null) {
                    largestArmyHolder.removeCard(state.getLargestArmyCard());
                }
                state.setRawLargestArmyHolder(newArmyHolder);
                if (newArmyHolder != null) {
                    newArmyHolder.addCard(state.getLargestArmyCard());
                }
            }
        }
    }
}
