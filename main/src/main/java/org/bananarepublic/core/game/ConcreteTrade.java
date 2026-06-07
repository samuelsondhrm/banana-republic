package org.bananarepublic.core.game;

import org.bananarepublic.api.model.Bank;
import org.bananarepublic.api.model.Player;
import org.bananarepublic.api.model.ResourceType;
import org.bananarepublic.api.model.Response;
import org.bananarepublic.api.model.TradeOffer;
import org.bananarepublic.api.model.TradeState;

import java.util.Map;

public class ConcreteTrade implements TradeState {
    private final GameContextState state;

    // TODO: Unused attributes, hapus aja kalau ga perlu
    private TradeOffer activeOffer = null;
    private Player activeProposer = null;

    // TODO; DESIGN ISSUE FIX
    // jujur agak ngaco ini ada TradeOffer active offer di TradeState
    // bakal race condition kl ada double counter trade (coba bayangin)

    // or kl ga race condition pun ini menurutku salah konsep
    // trader ini service/mediator, jgn state namanya
    // jd harusnya stateless, jgn nyimpen data (GameData yg nyimpen data)
    // kan di OfferTrade, Reject, Counter dll. itu udah ada trade yg dikasih
    // ga usah disimpen lg sebagai atribut di sini, pass aja itu ke view/model
    // TODO: rencananya kasih mediator ke ViewModel/Controller

    public ConcreteTrade(GameContextState state) {
        this.state = state;
    }

    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        Player currentPlayer = state.getPlayers().get(state.getCurrentPlayerIndex());
        if (!proposer.equals(currentPlayer)) {
            return Response.err("Only the active player can propose a trade");
        }
        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            if (proposer.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response.err("Proposer does not have enough " + entry.getKey() + " to offer");
            }
        }

        for (ResourceType type : trade.getOffer().keySet()) {
            int offerQty = trade.getOffer().getOrDefault(type, 0);
            int requestQty = trade.getRequest().getOrDefault(type, 0);
            if (offerQty > 0 && requestQty > 0) {
                return Response.err("You cannot trade a resource for itself");
            }
        }

        this.activeOffer = trade;
        this.activeProposer = proposer;
        return Response.ok("Trade offer proposed successfully");
    }

    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        return acceptTrade(bank, trade);
    }

    @Override
    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        for (Map.Entry<ResourceType, Integer> entry : counter.getOffer().entrySet()) {
            if (proposer.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response.err("Counter-proposer does not have enough " + entry.getKey() + " to offer");
            }
        }
        for (ResourceType type : counter.getOffer().keySet()) {
            int offerQty = counter.getOffer().getOrDefault(type, 0);
            int requestQty = counter.getRequest().getOrDefault(type, 0);
            if (offerQty > 0 && requestQty > 0) {
                return Response.err("You cannot trade a resource for itself");
            }
        }
        this.activeOffer = counter;
        this.activeProposer = proposer;
        return Response.ok("Counter offer proposed successfully");
    }

    @Override
    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        Player currentPlayer = state.getPlayers().get(state.getCurrentPlayerIndex());
        Player proposer = acceptor.equals(currentPlayer) ? activeProposer : currentPlayer;
        if (proposer == null) {
            return Response.err("No active trade proposer found");
        }

        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            if (proposer.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response
                        .err(proposer.getName() + " does not have enough " + entry.getKey() + " to complete the trade");
            }
        }
        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            if (acceptor.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response
                        .err(acceptor.getName() + " does not have enough " + entry.getKey() + " to complete the trade");
            }
        }

        // Execute transfer
        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            proposer.removeResource(entry.getKey(), entry.getValue());
            acceptor.addResource(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            acceptor.removeResource(entry.getKey(), entry.getValue());
            proposer.addResource(entry.getKey(), entry.getValue());
        }

        this.activeOffer = null;
        this.activeProposer = null;

        return Response.ok("Trade accepted and executed successfully");
    }

    @Override
    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        Player proposer = state.getPlayers().get(state.getCurrentPlayerIndex());
        if (proposer == null) {
            return Response.err("No active player to trade with the bank");
        }

        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            if (proposer.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response.err("You do not have enough " + entry.getKey() + " to trade");
            }
        }

        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            if (!acceptor.hasResource(entry.getKey(), entry.getValue())) {
                return Response.err("The bank does not have enough " + entry.getKey() + " in supply");
            }
        }

        int totalGainedExpected = 0;
        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            ResourceType offeredResource = entry.getKey();
            int offeredQty = entry.getValue();
            if (offeredQty > 0) {
                int ratio = acceptor.getTradeRatio(proposer, offeredResource);
                if (offeredQty % ratio != 0) {
                    return Response.err("Offered quantity of " + offeredResource + " (" + offeredQty
                            + ") must be a multiple of the trade ratio " + ratio + ":1");
                }
                totalGainedExpected += offeredQty / ratio;
            }
        }

        int totalWanted = 0;
        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            totalWanted += entry.getValue();
        }

        if (totalWanted == 0) {
            return Response.err("You must request at least one resource");
        }

        if (totalGainedExpected != totalWanted) {
            return Response
                    .err("Offered resources do not match the required trade ratio for requested resources (expected "
                            + totalGainedExpected + " units, requested " + totalWanted + ")");
        }

        for (ResourceType type : trade.getOffer().keySet()) {
            int offerQty = trade.getOffer().getOrDefault(type, 0);
            int requestQty = trade.getRequest().getOrDefault(type, 0);
            if (offerQty > 0 && requestQty > 0) {
                return Response.err("You cannot trade a resource for itself");
            }
        }

        for (Map.Entry<ResourceType, Integer> entry : trade.getOffer().entrySet()) {
            proposer.removeResource(entry.getKey(), entry.getValue());
            acceptor.returnResource(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<ResourceType, Integer> entry : trade.getRequest().entrySet()) {
            acceptor.takeResource(entry.getKey(), entry.getValue());
            proposer.addResource(entry.getKey(), entry.getValue());
        }

        return Response.ok("Bank trade executed successfully");
    }

    @Override
    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        this.activeOffer = null;
        this.activeProposer = null;
        return Response.ok("Trade rejected successfully");
    }
}
