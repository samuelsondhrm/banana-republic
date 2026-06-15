package org.bananarepublic.core.service.trade;

import org.bananarepublic.api.domain.Bank;
import org.bananarepublic.api.domain.Player;
import org.bananarepublic.api.domain.ResourceType;
import org.bananarepublic.api.support.Response;
import org.bananarepublic.api.domain.TradeOffer;
import org.bananarepublic.core.engine.GameData;

import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;

/**
 * DefaultTradeService represents the Default trade service class.
 */
public class DefaultTradeService implements TradeService {
    /**
     * The state.
     */
    private final GameData state;

    /**
     * The active proposer.
     */
    private Player activeProposer = null;

    /**
     * Constructs a new DefaultTradeService.
     *
     * @param state the state
     */
    public DefaultTradeService(GameData state) {
        this.state = state;
    }

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @return the offer trade value
     */
    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade) {
        if (proposer == null) {
            return Response.err("Trade proposer is required");
        }
        Player currentPlayer = state.getPlayers().get(state.getCurrentPlayerIndex());
        if (!proposer.equals(currentPlayer)) {
            return Response.err("Only the active player can propose a trade");
        }

        // var offer = trade.getOffer().entrySet().stream().filter(e -> e.getValue() >
        // 0).collect(Collectors.toMap());
        // var request = trade.getRequest().entrySet().stream().filter(e -> e.getValue()
        // > 0);

        Response<Void> validation = validateTradeShape(trade);
        if (!validation.isSuccess()) {
            return validation;
        }
        validation = validatePlayerCanPay(proposer, trade.getOffer(), "Proposer");
        if (!validation.isSuccess()) {
            return validation;
        }

        this.activeProposer = proposer;
        return Response.ok("Trade offer proposed successfully");
    }

    /**
     * Offer trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @param bank     the bank
     * @return the offer trade value
     */
    @Override
    public Response<Void> offerTrade(Player proposer, TradeOffer trade, Bank bank) {
        Player currentPlayer = state.getPlayers().get(state.getCurrentPlayerIndex());
        if (proposer == null || !proposer.equals(currentPlayer)) {
            return Response.err("Only the active player can trade with the bank");
        }
        return acceptTrade(bank, trade);
    }

    /**
     * Counter trade.
     *
     * @param originalProposer the original proposer
     * @param counter          the counter
     * @param proposer         the proposer
     * @return the counter trade value
     */
    @Override
    public Response<Void> counterTrade(Player originalProposer, TradeOffer counter, Player proposer) {
        if (originalProposer == null || proposer == null) {
            return Response.err("Trade participants are required");
        }
        if (originalProposer.equals(proposer)) {
            return Response.err("A player cannot counter-trade with themselves");
        }
        Player currentPlayer = state.getPlayers().get(state.getCurrentPlayerIndex());
        if (!originalProposer.equals(currentPlayer) && !proposer.equals(currentPlayer)) {
            return Response.err("All domestic trades must involve the active player");
        }

        Response<Void> validation = validateTradeShape(counter);
        if (!validation.isSuccess()) {
            return validation;
        }
        validation = validatePlayerCanPay(proposer, counter.getOffer(), "Counter-proposer");
        if (!validation.isSuccess()) {
            return validation;
        }

        this.activeProposer = proposer;
        return Response.ok("Counter offer proposed successfully");
    }

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade    the trade
     * @return the accept trade value
     */
    @Override
    public Response<Void> acceptTrade(Player acceptor, TradeOffer trade) {
        if (acceptor == null) {
            return Response.err("Trade acceptor is required");
        }
        Response<Void> validation = validateTradeShape(trade);
        if (!validation.isSuccess()) {
            return validation;
        }

        Player currentPlayer = state.getPlayers().get(state.getCurrentPlayerIndex());
        Player proposer = acceptor.equals(currentPlayer) ? activeProposer : currentPlayer;
        if (proposer == null) {
            return Response.err("No active trade proposer found");
        }
        if (proposer.equals(acceptor)) {
            return Response.err("A player cannot trade with themselves");
        }
        if (!proposer.equals(currentPlayer) && !acceptor.equals(currentPlayer)) {
            return Response.err("All domestic trades must involve the active player");
        }

        validation = validatePlayerCanPay(proposer, trade.getOffer(), proposer.getName());
        if (!validation.isSuccess()) {
            return validation;
        }
        validation = validatePlayerCanPay(acceptor, trade.getRequest(), acceptor.getName());
        if (!validation.isSuccess()) {
            return validation;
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

        this.activeProposer = null;

        return Response.ok("Trade accepted and executed successfully");
    }

    /**
     * Accept trade.
     *
     * @param acceptor the acceptor
     * @param trade    the trade
     * @return the accept trade value
     */
    @Override
    public Response<Void> acceptTrade(Bank acceptor, TradeOffer trade) {
        Player proposer = state.getPlayers().get(state.getCurrentPlayerIndex());
        if (proposer == null) {
            return Response.err("No active player to trade with the bank");
        }

        Response<Void> validation = validateTradeShape(trade);
        if (!validation.isSuccess()) {
            return validation;
        }
        validation = validatePlayerCanPay(proposer, trade.getOffer(), "You");
        if (!validation.isSuccess()) {
            return validation;
        }
        if (trade.getOffer().size() > 1) {
            return Response.err("Bank trades must offer one resource type at a time");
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

    /**
     * Reject trade.
     *
     * @param proposer the proposer
     * @param trade    the trade
     * @return the reject trade value
     */
    @Override
    public Response<Void> rejectTrade(Player proposer, TradeOffer trade) {
        this.activeProposer = null;
        return Response.ok("Trade rejected successfully");
    }

    /**
     * Validate trade shape.
     *
     * @param trade the trade
     * @return the validate trade shape value
     */
    private Response<Void> validateTradeShape(TradeOffer trade) {
        if (trade == null) {
            return Response.err("Trade offer is required");
        }
        Response<Void> offerValidation = validatePositiveResources(trade.getOffer(), "offer");
        if (!offerValidation.isSuccess()) {
            return offerValidation;
        }
        Response<Void> requestValidation = validatePositiveResources(trade.getRequest(), "request");
        if (!requestValidation.isSuccess()) {
            return requestValidation;
        }
        if (trade.getOffer().isEmpty()) {
            return Response.err("Trade offer must include at least one offered resource");
        }
        if (trade.getRequest().isEmpty()) {
            return Response.err("Trade offer must request at least one resource");
        }
        for (ResourceType type : trade.getOffer().keySet()) {
            int offerQty = trade.getOffer().getOrDefault(type, 0);
            int requestQty = trade.getRequest().getOrDefault(type, 0);
            if (offerQty > 0 && requestQty > 0) {
                return Response.err("You cannot trade a resource for itself");
            }
        }
        return Response.ok("Trade is valid");
    }

    /**
     * Validate positive resources.
     *
     * @param resources the resources
     * @param label     the label
     * @return the validate positive resources value
     */
    private Response<Void> validatePositiveResources(Map<ResourceType, Integer> resources, String label) {
        boolean exist = false;
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (entry.getKey() == null) {
                return Response.err("Trade " + label + " contains an unknown resource");
            }
            if (entry.getValue() == null || entry.getValue() < 0) {
                return Response.err("Trade " + label + " quantities must be positive");
            }
            if (entry.getValue() > 0) {
                exist = true;
            }
        }
        if (!exist) {
            return Response.err("Trade " + label + " has no resource.");
        }
        return Response.ok("Resources are valid");
    }

    /**
     * Validate player can pay.
     *
     * @param player    the player
     * @param resources the resources
     * @param label     the label
     * @return the validate player can pay value
     */
    private Response<Void> validatePlayerCanPay(Player player, Map<ResourceType, Integer> resources, String label) {
        for (Map.Entry<ResourceType, Integer> entry : resources.entrySet()) {
            if (player.getResourceCount(entry.getKey()) < entry.getValue()) {
                return Response.err(label + " does not have enough " + entry.getKey() + " to complete the trade");
            }
        }
        return Response.ok("Player can pay");
    }
}
