package org.bananarepublic.core.engine;

import java.util.List;

import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.GameSetup;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.core.board.DefaultBoard;
import org.bananarepublic.core.player.DefaultBank;
import org.bananarepublic.core.service.achievement.AchievementService;
import org.bananarepublic.core.service.achievement.DefaultAchievementService;
import org.bananarepublic.core.service.card.DefaultDevelopmentCardService;
import org.bananarepublic.core.service.construction.DefaultConstructionService;
import org.bananarepublic.core.service.production.DefaultProductionService;
import org.bananarepublic.core.service.robber.DefaultRobberService;
import org.bananarepublic.core.service.robber.RobberService;
import org.bananarepublic.core.service.trade.DefaultTradeService;
import org.bananarepublic.core.service.turn.DefaultTurnService;

/**
 * GameEngineFactory represents the Game engine factory class.
 */
public final class GameEngineFactory {
    /**
     * Constructs a new GameEngineFactory.
     */
    private GameEngineFactory() {
    }

    /**
     * Create.
     *
     * @param setup the setup
     * @return the create value
     */
    public static GameEngine create(GameSetup setup) {
        return create(new GameData(setup));
    }

    /**
     * Restore.
     *
     * @param board the board
     * @param players the players
     * @param bank the bank
     * @param deck the deck
     * @return the restore value
     */
    public static GameEngine restore(
            DefaultBoard board,
            List<Player> players,
            DefaultBank bank,
            List<DevelopmentCard> deck) {
        return create(new GameData(board, players, bank, deck));
    }

    /**
     * Create.
     *
     * @param data the data
     * @return the create value
     */
    private static GameEngine create(GameData data) {
        AchievementService achievementService = new DefaultAchievementService(data);
        RobberService robberService = new DefaultRobberService(data);
        CardEffectScopeAdapter scope = new CardEffectScopeAdapter(data, robberService);
        GameEngine engine = new GameEngine(
                data,
                new DefaultTurnService(data, achievementService),
                new DefaultConstructionService(data),
                new DefaultProductionService(data),
                new DefaultDevelopmentCardService(data, scope),
                robberService,
                new DefaultTradeService(data),
                achievementService);
        scope.setEngine(engine);
        return engine;
    }

    /**
     * CardEffectScopeAdapter represents the Card effect scope adapter class.
     */
    private static final class CardEffectScopeAdapter implements org.bananarepublic.api.plugin.card.CardEffectScope {
        /**
         * The data.
         */
        private final GameData data;
        /**
         * The robber service.
         */
        private final RobberService robberService;
        /**
         * The engine.
         */
        private GameEngine engine;

        /**
         * Constructs a new CardEffectScopeAdapter.
         *
         * @param data the data
         * @param robberService the robber service
         */
        CardEffectScopeAdapter(GameData data, RobberService robberService) {
            this.data = data;
            this.robberService = robberService;
        }

        /**
         * Sets the engine.
         *
         * @param engine the engine
         */
        void setEngine(GameEngine engine) {
            this.engine = engine;
        }

        /**
         * View.
         *
         * @return the view value
         */
        @Override
        public org.bananarepublic.api.engine.GameView view() {
            return engine == null ? data : engine;
        }

        /**
         * Bank.
         *
         * @return the bank value
         */
        @Override
        public org.bananarepublic.api.domain.Bank bank() {
            return data.getBank();
        }

        /**
         * Move purple nimon.
         *
         * @param player the player
         * @param board the board
         * @param target the target
         * @return the move purple nimon value
         */
        @Override
        public org.bananarepublic.api.support.Response<Void> movePurpleNimon(
                org.bananarepublic.api.domain.Player player,
                org.bananarepublic.api.board.Board board,
                org.bananarepublic.api.board.Hex target) {
            return robberService.movePurpleNimon(player, board, target);
        }

        /**
         * Rob purple nimon.
         *
         * @param robber the robber
         * @param robbed the robbed
         * @return the rob purple nimon value
         */
        @Override
        public org.bananarepublic.api.support.Response<org.bananarepublic.api.domain.ResourceType> robPurpleNimon(
                org.bananarepublic.api.domain.Player robber,
                org.bananarepublic.api.domain.Player robbed) {
            return robberService.robPurpleNimon(robber, robbed);
        }
    }
}
