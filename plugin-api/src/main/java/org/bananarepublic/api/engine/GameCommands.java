package org.bananarepublic.api.engine;

import java.util.Collection;

import org.bananarepublic.api.board.Board;
import org.bananarepublic.api.board.Edge;
import org.bananarepublic.api.board.Hex;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.DevelopmentCard;
import org.bananarepublic.api.domain.DiceResult;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.api.support.Response;

public interface GameCommands {
    Collection<Vertex> getValidPostPlacements(Player player);

    Collection<Edge> getValidRoadPlacements(Player player);

    Collection<Vertex> getValidLabPlacements(Player player);

    Collection<Vertex> getValidInitialPlacements();

    Response<DiceResult> rollDice();

    Response<DiceResult> rollDice(int d1, int d2);

    Response<Void> gatherResource(int diceNumber, Board board);

    Response<Void> buildRoad(Player builder, Board board, Edge edge, Bank bank);

    Response<Void> buildWatchTower(Player builder, Board board, Vertex vertex, Bank bank);

    Response<Void> upgradeLab(Player builder, Board board, Vertex vertex);

    Response<DevelopmentCard> buyDevelopmentCard(Player user);

    Response<Void> useDevelopmentCard(Player user, DevelopmentCard card);

    Response<Void> endTurn();

    Response<Player> checkStatus();

    Response<Void> offerTrade(Player proposer, TradeOffer trade);

    Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank);

    Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer);

    Response<Void> acceptTrade(Player acceptor, TradeOffer trade);

    Response<Void> acceptTrade(Bank acceptor, TradeOffer trade);

    Response<Void> rejectTrade(Player proposer, TradeOffer trade);

    Response<Void> movePurpleNimon(Player player, Board board, Hex target);

    Response<ResourceType> robPurpleNimon(Player robber, Player robbed);

    void updateAchievements();

    void addDevelopmentCardToDeck(DevelopmentCard card);
}
