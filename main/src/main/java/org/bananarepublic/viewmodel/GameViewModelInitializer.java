package org.bananarepublic.viewmodel;

import org.bananarepublic.api.board.Tile;
import org.bananarepublic.api.board.Vertex;
import org.bananarepublic.api.board.Edge;

public interface GameViewModelInitializer {
    void initialize(GameViewModel vm);

    void declareVictory(GameViewModel vm);

    void executeBankTrade(GameViewModel vm,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want);

    void executePlayerTrade(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want);

    void rejectPlayerTrade(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName);

    void executeCounterOfferAccept(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> offer,
            java.util.Map<org.bananarepublic.api.model.ResourceType, java.lang.Integer> want);

    void rejectCounterOffer(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName);

    void logCounterOfferReply(GameViewModel vm, java.lang.String proposerName, java.lang.String responderName);

    void rollDice(GameViewModel vm, Integer manualD1, Integer manualD2);

    void buildPost(GameViewModel vm, String vertexId);

    void buildLab(GameViewModel vm, String vertexId);

    void buildRoad(GameViewModel vm, String startVertexId, String endVertexId);

    void buyDevCard(GameViewModel vm);

    void moveRobber(GameViewModel vm, Tile targetTile);

    void stealFrom(GameViewModel vm, int targetPlayerId);

    void endTurn(GameViewModel vm);

    boolean canPlacePostAt(GameViewModel vm, Vertex vertex);

    boolean canPlaceLabAt(GameViewModel vm, Vertex vertex);

    boolean canPlaceRoadAt(GameViewModel vm, Edge edge);
}
