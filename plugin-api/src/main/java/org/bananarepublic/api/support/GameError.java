package org.bananarepublic.api.support;

/**
 * GameError represents the Game error record.
 *
 * @param message the error message
 * @param code    the error code
 */
public record GameError(String message, ErrorCode code) {
    /**
     * Constructs a new GameError.
     *
     * @param message the message
     */
    public GameError(String message) {
        this(message, ErrorCode.UNKNOWN);
    }
}
