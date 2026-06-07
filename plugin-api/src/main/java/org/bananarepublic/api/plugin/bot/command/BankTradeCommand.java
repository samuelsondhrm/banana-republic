package org.bananarepublic.api.plugin.bot.command;

import org.bananarepublic.api.domain.TradeOffer;

/**
 * BankTradeCommand represents the Bank trade command record.
 *
 * @param trade the trade offer to execute with the bank
 */
public record BankTradeCommand(TradeOffer trade) implements BotCommand {
}
