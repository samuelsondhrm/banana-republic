package org.bananarepublic.core.service.trade;

import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.api.support.Response;

public interface TradeService {
    Response<Void> offerTrade(Player proposer, TradeOffer trade);

    Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank);

    Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer);

    Response<Void> acceptTrade(Player acceptor, TradeOffer trade);

    Response<Void> acceptTrade(Bank acceptor, TradeOffer trade);

    Response<Void> rejectTrade(Player proposer, TradeOffer trade);
}
