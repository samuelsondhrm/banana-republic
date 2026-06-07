package org.bananarepublic.core.setup;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.GameSetup;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.player.DefaultPlayer;
import org.bananarepublic.core.card.KnightCard;
import org.bananarepublic.core.card.MonopolyCard;
import org.bananarepublic.core.card.RoadBuildingCard;
import org.bananarepublic.core.card.VictoryPointCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * DefaultGameSetup represents the Default game setup class.
 */
public class DefaultGameSetup implements GameSetup {
    /**
     * The player configs.
     */
    private final List<PlayerConfig> playerConfigs;
    /**
     * The seed.
     */
    private final long seed;

    /**
     * PlayerConfig represents the Player config record.
     *
     * @param id    the player id
     * @param name  the player display name
     * @param color the player color id
     * @param type  the player controller type
     */
    public static record PlayerConfig(int id, String name, String color, String type) {
    }

    /**
     * Constructs a new DefaultGameSetup.
     *
     * @param configs the configs
     * @param seed    the seed
     */
    public DefaultGameSetup(List<PlayerConfig> configs, long seed) {
        this.playerConfigs = configs;
        this.seed = seed;
    }

    /**
     * Setup players.
     *
     * @param board the board
     * @return the setup players value
     */
    @Override
    public List<Player> setupPlayers(Board board) {
        List<Player> players = new ArrayList<>();
        for (PlayerConfig config : playerConfigs) {
            players.add(new DefaultPlayer(config.id(), config.name(), config.color(), board));
        }
        return players;
    }

    /**
     * Setup board generator.
     *
     * @return the setup board generator value
     */
    @Override
    public BoardGenerator setupBoardGenerator() {
        return new DefaultBoardGenerator(seed);
    }

    /**
     * Setup development cards.
     *
     * @return the setup development cards value
     */
    @Override
    public List<DevelopmentCard> setupDevelopmentCards() {
        List<DevelopmentCard> deck = new ArrayList<>();
        // Add 14 Knights (Penjaga)
        for (int i = 0; i < 14; i++) {
            deck.add(KnightCard.INSTANCE);
        }
        // Add 3 Monopoly (Monopoli)
        for (int i = 0; i < 3; i++) {
            deck.add(MonopolyCard.INSTANCE);
        }
        // Add 3 Road Building (Pembangunan Jalan)
        for (int i = 0; i < 3; i++) {
            deck.add(RoadBuildingCard.INSTANCE);
        }
        // Add 5 Victory Points (Prestasi)
        for (int i = 0; i < 5; i++) {
            deck.add(VictoryPointCard.INSTANCE);
        }
        // Shuffle using the seed
        Collections.shuffle(deck, new Random(seed));
        return deck;
    }
}
