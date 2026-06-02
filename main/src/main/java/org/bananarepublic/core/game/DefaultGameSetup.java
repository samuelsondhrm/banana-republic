package org.bananarepublic.core.game;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.GameSetup;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.model.ConcretePlayer;
import org.bananarepublic.core.model.KnightCard;
import org.bananarepublic.core.model.MonopolyCard;
import org.bananarepublic.core.model.RoadBuildingCard;
import org.bananarepublic.core.model.VictoryPointCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class DefaultGameSetup implements GameSetup {
    private final List<PlayerConfig> playerConfigs;
    private final long seed;

    public static record PlayerConfig(int id, String name, String color, String type) {
    }

    public DefaultGameSetup(List<PlayerConfig> configs, long seed) {
        this.playerConfigs = configs;
        this.seed = seed;
    }

    @Override
    public List<Player> setupPlayers(Board board) {
        List<Player> players = new ArrayList<>();
        for (PlayerConfig config : playerConfigs) {
            players.add(new ConcretePlayer(config.id(), config.name(), config.color(), board));
        }
        return players;
    }

    @Override
    public BoardGenerator setupBoardGenerator() {
        return new DefaultBoardGenerator(seed);
    }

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
