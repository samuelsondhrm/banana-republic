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

public final class GameEngineFactory {
    private GameEngineFactory() {
    }

    public static GameEngine create(GameSetup setup) {
        return create(new GameData(setup));
    }

    public static GameEngine restore(
            DefaultBoard board,
            List<Player> players,
            DefaultBank bank,
            List<DevelopmentCard> deck) {
        return create(new GameData(board, players, bank, deck));
    }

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

    private static final class CardEffectScopeAdapter implements org.bananarepublic.api.plugin.card.CardEffectScope {
        private final GameData data;
        private final RobberService robberService;
        private GameEngine engine;

        CardEffectScopeAdapter(GameData data, RobberService robberService) {
            this.data = data;
            this.robberService = robberService;
        }

        void setEngine(GameEngine engine) {
            this.engine = engine;
        }

        @Override
        public org.bananarepublic.api.engine.GameView view() {
            return engine == null ? data : engine;
        }

        @Override
        public org.bananarepublic.api.domain.Bank bank() {
            return data.getBank();
        }

        @Override
        public org.bananarepublic.api.support.Response<Void> movePurpleNimon(
                org.bananarepublic.api.domain.Player player,
                org.bananarepublic.api.board.Board board,
                org.bananarepublic.api.board.Hex target) {
            return robberService.movePurpleNimon(player, board, target);
        }

        @Override
        public org.bananarepublic.api.support.Response<org.bananarepublic.api.domain.ResourceType> robPurpleNimon(
                org.bananarepublic.api.domain.Player robber,
                org.bananarepublic.api.domain.Player robbed) {
            return robberService.robPurpleNimon(robber, robbed);
        }
    }
}
