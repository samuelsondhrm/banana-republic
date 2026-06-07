package org.bananarepublic.api.plugin.bot.command;

/**
 * BuildRoadCommand represents the Build road command record.
 *
 * @param startVertexId the starting vertex id for the road
 * @param endVertexId   the ending vertex id for the road
 */
public record BuildRoadCommand(String startVertexId, String endVertexId) implements BotCommand {
}
