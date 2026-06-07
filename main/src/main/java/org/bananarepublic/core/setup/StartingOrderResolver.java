package org.bananarepublic.core.setup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.bananarepublic.api.domain.Player;

/**
 * Resolves the initial turn order by rolling two dice for each player and
 * rerolling only tied players until every final roll is unique.
 */
public final class StartingOrderResolver {

    /**
     * Constructs a new StartingOrderResolver.
     */
    private StartingOrderResolver() {
    }

    /**
     * Rolls starting-order dice and returns players sorted by final roll.
     *
     * @param players players to order
     * @param random  random source used for dice rolls
     * @return resolved order and roll history
     */
    public static Result resolve(List<Player> players, Random random) {
        Map<Player, PlayerRoll> rolls = new LinkedHashMap<>();
        for (Player player : players) {
            rolls.put(player, new PlayerRoll(player.getId(), player.getName(), new ArrayList<>()));
        }

        Set<Player> pending = new LinkedHashSet<>(players);
        while (!pending.isEmpty()) {
            for (Player player : pending) {
                rolls.get(player).rolls().add(rollTwoDice(random));
            }
            pending = findTiedPlayers(rolls);
        }

        List<Player> orderedPlayers = new ArrayList<>(players);
        orderedPlayers.sort((left, right) -> Integer.compare(
                rolls.get(right).finalRoll(),
                rolls.get(left).finalRoll()));
        return new Result(List.copyOf(orderedPlayers), List.copyOf(rolls.values()));
    }

    /**
     * Rolls two six-sided dice.
     *
     * @param random random source
     * @return sum of two dice
     */
    private static int rollTwoDice(Random random) {
        return random.nextInt(6) + 1 + random.nextInt(6) + 1;
    }

    /**
     * Finds players whose latest rolls are tied.
     *
     * @param rolls roll records keyed by player
     * @return players that must reroll
     */
    private static Set<Player> findTiedPlayers(Map<Player, PlayerRoll> rolls) {
        Map<Integer, List<Player>> byRoll = new HashMap<>();
        for (Map.Entry<Player, PlayerRoll> entry : rolls.entrySet()) {
            byRoll.computeIfAbsent(entry.getValue().finalRoll(), ignored -> new ArrayList<>()).add(entry.getKey());
        }

        Set<Player> tied = new LinkedHashSet<>();
        for (List<Player> playersWithRoll : byRoll.values()) {
            if (playersWithRoll.size() > 1) {
                tied.addAll(playersWithRoll);
            }
        }
        return tied;
    }

    /**
     * Starting-order result.
     *
     * @param playersInOrder players sorted from first to last
     * @param rollHistory    roll history for every player
     */
    public record Result(List<Player> playersInOrder, List<PlayerRoll> rollHistory) {
    }

    /**
     * Starting-order rolls for one player.
     *
     * @param playerId   player id
     * @param playerName player name
     * @param rolls      all rolls, including tie rerolls
     */
    public record PlayerRoll(int playerId, String playerName, List<Integer> rolls) {

        /**
         * Returns the final non-tied roll.
         *
         * @return latest roll
         */
        public int finalRoll() {
            return rolls.getLast();
        }

        /**
         * Returns whether this player needed at least one reroll.
         *
         * @return {@code true} if more than one roll was recorded
         */
        public boolean hadTieReroll() {
            return rolls.size() > 1;
        }
    }
}
