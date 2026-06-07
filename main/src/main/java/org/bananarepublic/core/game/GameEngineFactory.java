package org.bananarepublic.core.game;

import java.util.List;

import org.bananarepublic.api.model.DevelopmentCard;
import org.bananarepublic.api.model.GameSetup;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.core.board.ConcreteBoard;
import org.bananarepublic.core.model.ConcreteBank;

public final class GameEngineFactory {
    private GameEngineFactory() {
    }

    public static GameEngine create(GameSetup setup) {
        return create(new GameData(setup));
    }

    public static GameEngine restore(
            ConcreteBoard board,
            List<Player> players,
            ConcreteBank bank,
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

    private static final class CardEffectScopeAdapter implements org.bananarepublic.api.model.CardEffectScope {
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
        public org.bananarepublic.api.model.GameView view() {
            return engine == null ? data : engine;
        }

        @Override
        public org.bananarepublic.api.model.Bank bank() {
            return data.getBank();
        }

        @Override
        public org.bananarepublic.api.model.Response<Void> movePurpleNimon(
                org.bananarepublic.api.model.Player player,
                org.bananarepublic.api.board.Board board,
                org.bananarepublic.api.board.Hex target) {
            return robberService.movePurpleNimon(player, board, target);
        }

        @Override
        public org.bananarepublic.api.model.Response<org.bananarepublic.api.model.ResourceType> robPurpleNimon(
                org.bananarepublic.api.model.Player robber,
                org.bananarepublic.api.model.Player robbed) {
            return robberService.robPurpleNimon(robber, robbed);
        }
    }
}
