package org.bananarepublic.core.service.turn;

import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.core.engine.GameData;
import org.bananarepublic.core.service.achievement.AchievementService;

import java.util.Optional;

/**
 * DefaultTurnService represents the Default turn service class.
 */
public class DefaultTurnService implements TurnService {
    /**
     * The state.
     */
    private final GameData state;
    /**
     * The achievement.
     */
    private final AchievementService achievement;

    /**
     * Constructs a new DefaultTurnService.
     *
     * @param state the state
     * @param achievement the achievement
     */
    public DefaultTurnService(GameData state, AchievementService achievement) {
        this.state = state;
        this.achievement = achievement;
    }

    /**
     * Gets the current player.
     *
     * @return the get current player value
     */
    @Override
    public Player getCurrentPlayer() {
        return state.getPlayers().get(state.getCurrentPlayerIndex());
    }

    /**
     * Gets the current player index.
     *
     * @return the get current player index value
     */
    @Override
    public int getCurrentPlayerIndex() {
        return state.getCurrentPlayerIndex();
    }

    /**
     * Gets the turn counter.
     *
     * @return the get turn counter value
     */
    @Override
    public int getTurnCounter() {
        return state.getTurnCounter();
    }

    /**
     * Checks if the setup phase.
     *
     * @return the is setup phase value
     */
    @Override
    public boolean isSetupPhase() {
        if (state.getSetup() == null) {
            return false;
        }
        try {
            state.getSetup().getCurrentPlayerID();
            return true;
        } catch (UnsupportedOperationException e) {
            return false;
        }
    }

    /**
     * Checks if the game over.
     *
     * @return the is game over value
     */
    @Override
    public boolean isGameOver() {
        return state.isGameOver();
    }

    /**
     * Gets the winner.
     *
     * @return the get winner value
     */
    @Override
    public Optional<Player> getWinner() {
        for (Player player : state.getPlayers()) {
            if (player.getPublicPoints() + player.getSecretPoints() >= 10) {
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }

    /**
     * End turn.
     *
     * @return the end turn value
     */
    @Override
    public Response<Void> endTurn() {
        state.getBoughtThisTurn().clear();
        state.setPlayedDevCardThisTurn(false);
        int nextIndex = (state.getCurrentPlayerIndex() + 1) % state.getPlayers().size();
        state.setCurrentPlayerIndex(nextIndex);
        state.setTurnCounter(state.getTurnCounter() + 1);
        return Response.ok("Turn ended. It is now " + state.getPlayers().get(nextIndex).getName() + "'s turn.");
    }

    /**
     * Check status.
     *
     * @return the check status value
     */
    @Override
    public Response<Player> checkStatus() {
        achievement.updateAchievements();

        Optional<Player> winner = getWinner();
        if (winner.isPresent()) {
            state.setGameOver(true);
            return Response.ok(winner.get(), winner.get().getName() + " wins the game!");
        }

        return Response.ok("Status checked");
    }
}
