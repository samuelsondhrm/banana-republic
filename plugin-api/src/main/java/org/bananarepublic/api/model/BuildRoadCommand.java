package org.bananarepublic.api.model;

public record BuildRoadCommand(String startVertexId, String endVertexId) implements BotCommand {
}
