package org.bananarepublic.api.plugin.bot.command;

import org.bananarepublic.api.domain.TradeOffer;

public record BankTradeCommand(TradeOffer trade) implements BotCommand {
}
