package org.bananarepublic.api.plugin.bot.command;

import org.bananarepublic.api.domain.TradeOffer;

/**
 * BankTradeCommand represents the Bank trade command record.
 */
public record BankTradeCommand(TradeOffer trade) implements BotCommand {
}
