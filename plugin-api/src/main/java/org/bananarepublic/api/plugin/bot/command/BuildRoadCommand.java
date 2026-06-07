package org.bananarepublic.api.plugin.bot.command;

/**
 * BuildRoadCommand represents the Build road command record.
 */
public record BuildRoadCommand(String startVertexId, String endVertexId) implements BotCommand {
}
