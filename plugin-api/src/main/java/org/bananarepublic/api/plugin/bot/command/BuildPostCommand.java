package org.bananarepublic.api.plugin.bot.command;

/**
 * BuildPostCommand represents the Build post command record.
 *
 * @param vertexId the target vertex id for the post
 */
public record BuildPostCommand(String vertexId) implements BotCommand {
}
