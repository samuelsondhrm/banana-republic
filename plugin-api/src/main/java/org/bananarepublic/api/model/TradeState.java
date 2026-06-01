package org.bananarepublic.api.model;

/**
 * Trade-specific slice of the game state.
 * Separated from GameState per ISP so trade-UI components and mediators
 * receive only the trade methods they need.
 */
public interface TradeState {
    Response<Void> offerTrade(Player proposer, TradeOffer trade);

    Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank);

    Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer);

    Response<Void> acceptTrade(Player acceptor, TradeOffer trade);

    Response<Void> acceptTrade(Bank acceptor, TradeOffer trade);

    Response<Void> rejectTrade(Player proposer, TradeOffer trade);
}
