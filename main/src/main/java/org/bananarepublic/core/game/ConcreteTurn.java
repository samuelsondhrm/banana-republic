package org.bananarepublic.core.game;

import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.game.Achievement;
import org.bananarepublic.api.game.Turn;

import java.util.Optional;

public class ConcreteTurn implements Turn {
    private final GameContextState state;
    private final Achievement achievement;

    public ConcreteTurn(GameContextState state, Achievement achievement) {
        this.state = state;
        this.achievement = achievement;
    }

    @Override
    public Player getCurrentPlayer() {
        return state.getPlayers().get(state.getCurrentPlayerIndex());
    }

    @Override
    public int getCurrentPlayerIndex() {
        return state.getCurrentPlayerIndex();
    }

    @Override
    public int getTurnCounter() {
        return state.getTurnCounter();
    }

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

    @Override
    public boolean isGameOver() {
        return state.isGameOver();
    }

    @Override
    public Optional<Player> getWinner() {
        for (Player player : state.getPlayers()) {
            if (player.getSecretPoints() >= 10) {
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }

    @Override
    public Response<Void> endTurn() {
        state.getBoughtThisTurn().clear();
        state.setPlayedDevCardThisTurn(false);
        int nextIndex = (state.getCurrentPlayerIndex() + 1) % state.getPlayers().size();
        state.setCurrentPlayerIndex(nextIndex);
        state.setTurnCounter(state.getTurnCounter() + 1);
        return Response.ok("Turn ended. It is now " + state.getPlayers().get(nextIndex).getName() + "'s turn.");
    }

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
