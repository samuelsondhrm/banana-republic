package org.bananarepublic.core.service.trade;

import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.api.support.Response;

/**
 * TradeService represents the Trade service interface.
 */
public interface TradeService {
    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade the trade
     * @return the offer trade value
     */
    Response<Void> offerTrade(Player proposer, TradeOffer trade);

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade the trade
     * @param bank the bank
     * @return the offer trade value
     */
    Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank);

    /**
     * Counter trade.
     *
     * @param originalProposer the original proposer
     * @param counter the counter
     * @param proposer the proposer
     * @return the counter trade value
     */
    Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer);

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade the trade
     * @return the accept trade value
     */
    Response<Void> acceptTrade(Player acceptor, TradeOffer trade);

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade the trade
     * @return the accept trade value
     */
    Response<Void> acceptTrade(Bank acceptor, TradeOffer trade);

    /**
     * Reject trade.
     *
     * @param proposer the proposer
     * @param trade the trade
     * @return the reject trade value
     */
    Response<Void> rejectTrade(Player proposer, TradeOffer trade);
}
