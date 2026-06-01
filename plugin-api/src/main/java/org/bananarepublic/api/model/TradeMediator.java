package org.bananarepublic.api.model;

/**
 * Interface for mediating trades between players. This can be implemented by
 * the game engine to handle trade logic, such as validating trades, updating
 * player resources, and ensuring that trades adhere to game rules.
 */
public interface TradeMediator {
    TradeOffer promptTrade(Player proposer);

    Response<TradeOffer> proposeTrade(Player proposer, TradeOffer trade);

    Response<TradeOffer> proposeTrade(Player proposer, TradeOffer trade, Bank bank);

    Player promptCounterTrade(Player counterProposer, TradeOffer originalTrade);

    Response<TradeOffer> counterTrade(Player counterProposer, TradeOffer counter, Player proposer);

    Response<TradeOffer> acceptTrade(Player acceptor, TradeOffer trade);

    Response<TradeOffer> acceptTrade(Bank acceptor, TradeOffer trade);

    Response<TradeOffer> rejectTrade(Player proposer, TradeOffer trade);
}
