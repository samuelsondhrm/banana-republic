package org.bananarepublic.api.model;

public record GameError(String message, ErrorCode code) {
    public GameError(String message) {
        this(message, ErrorCode.UNKNOWN);
    }
}
