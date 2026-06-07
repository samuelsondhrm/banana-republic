package org.bananarepublic.api.support;

import java.util.Optional;

/**
 * Typed result of a game operation.
 *
 * <p>
 * Create with factory methods:
 * 
 * <pre>
 *   Response.ok(data, "message")   // success with payload
 *   Response.ok("message")         // success, no payload  (use for Response&lt;Void&gt;)
 *   Response.err("message")        // failure with UNKNOWN code
 *   Response.err(new GameError(…)) // failure with specific ErrorCode
 * </pre>
 */
public final class Response<T> {
    private final T data;
    private final String message;
    private final GameError error;

    private Response(T data, String message, GameError error) {
        this.data = data;
        this.message = message;
        this.error = error;
    }

    public static <T> Response<T> ok(T data, String message) {
        return new Response<>(data, message, null);
    }

    public static <T> Response<T> ok(String message) {
        return new Response<>(null, message, null);
    }

    public static <T> Response<T> err(String message) {
        return new Response<>(null, message, new GameError(message));
    }

    public static <T> Response<T> err(GameError error) {
        return new Response<>(null, error.message(), error);
    }

    public boolean isSuccess() {
        return error == null;
    }

    public String message() {
        return message;
    }

    public Optional<T> getValue() {
        return Optional.ofNullable(data);
    }

    public Optional<GameError> getError() {
        return Optional.ofNullable(error);
    }
}
