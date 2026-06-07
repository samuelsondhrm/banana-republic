package org.bananarepublic.api.plugin.bot.command;

public record BuildRoadCommand(String startVertexId, String endVertexId) implements BotCommand {
}
