package org.bananarepublic.controller;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.BoardGenerator;
import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.GameSetup;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.board.DefaultBoardGenerator;
import org.bananarepublic.core.model.ConcretePlayer;
import java.util.*;

import org.bananarepublic.core.model.KnightCard;
import org.bananarepublic.core.model.MonopolyCard;
import org.bananarepublic.core.model.RoadBuildingCard;
import org.bananarepublic.core.model.VictoryPointCard;

public class DefaultGameSetup implements GameSetup {

    public record PlayerConfig(String name, String colorHex, String colorName, String type) {
    }

    private final List<PlayerConfig> configs;
    private final long seed;

    public DefaultGameSetup(List<PlayerConfig> configs) {
        this.configs = configs;
        this.seed = new Random().nextLong();
    }

    @Override
    public BoardGenerator setupBoardGenerator() {
        return new DefaultBoardGenerator(seed);
    }

    @Override
    public List<Player> setupPlayers(Board board) {
        List<Player> players = new ArrayList<>();
        List<PlayerConfig> shuffled = new ArrayList<>(configs);
        Collections.shuffle(shuffled, new Random(seed));
        for (int i = 0; i < shuffled.size(); i++) {
            PlayerConfig cfg = shuffled.get(i);
            players.add(new ConcretePlayer(i, cfg.name(), cfg.colorHex(), (ConcreteBoard) board));
        }
        return players;
    }

    @Override
    public List<DevelopmentCard> setupDevelopmentCards() {
        List<DevelopmentCard> deck = new ArrayList<>();
        // Add 14 Knights
        for (int i = 0; i < 14; i++) {
            deck.add(KnightCard.INSTANCE);
        }
        // Add 3 Monopoly
        for (int i = 0; i < 3; i++) {
            deck.add(MonopolyCard.INSTANCE);
        }
        // Add 3 Road Building
        for (int i = 0; i < 3; i++) {
            deck.add(RoadBuildingCard.INSTANCE);
        }
        // Add 5 Victory Points
        for (int i = 0; i < 5; i++) {
            deck.add(VictoryPointCard.INSTANCE);
        }
        // Shuffle using the seed
        Collections.shuffle(deck, new Random(seed));
        return deck;
    }
}
