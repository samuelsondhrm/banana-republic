package org.bananarepublic.api.model;

public record BankTradeCommand(TradeOffer trade) implements BotCommand {
}
