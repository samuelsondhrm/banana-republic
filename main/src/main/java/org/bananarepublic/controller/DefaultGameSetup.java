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
        for (int i = 0; i < configs.size(); i++) {
            PlayerConfig cfg = configs.get(i);
            players.add(new ConcretePlayer(i, cfg.name(), cfg.colorHex(), (ConcreteBoard) board));
        }
        return players;
    }

    @Override
    public List<DevelopmentCard> setupDevelopmentCards() {
        return new ArrayList<>(); // card plugin loaded separately
    }
}
