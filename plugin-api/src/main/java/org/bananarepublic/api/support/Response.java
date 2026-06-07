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
 *
 * @param <T> the payload type returned by a successful response
 */
public final class Response<T> {
    /**
     * The data.
     */
    private final T data;
    /**
     * The message.
     */
    private final String message;
    /**
     * The error.
     */
    private final GameError error;

    /**
     * Constructs a new Response.
     *
     * @param data    the data
     * @param message the message
     * @param error   the error
     */
    private Response(T data, String message, GameError error) {
        this.data = data;
        this.message = message;
        this.error = error;
    }

    /**
     * Ok.
     *
     * @param <T>     the payload type
     * @param data    the data
     * @param message the message
     * @return the ok value
     */
    public static <T> Response<T> ok(T data, String message) {
        return new Response<>(data, message, null);
    }

    /**
     * Ok.
     *
     * @param <T>     the payload type
     * @param message the message
     * @return the ok value
     */
    public static <T> Response<T> ok(String message) {
        return new Response<>(null, message, null);
    }

    /**
     * Err.
     *
     * @param <T>     the payload type
     * @param message the message
     * @return the err value
     */
    public static <T> Response<T> err(String message) {
        return new Response<>(null, message, new GameError(message));
    }

    /**
     * Err.
     *
     * @param <T>   the payload type
     * @param error the error
     * @return the err value
     */
    public static <T> Response<T> err(GameError error) {
        return new Response<>(null, error.message(), error);
    }

    /**
     * Checks if the success.
     *
     * @return the is success value
     */
    public boolean isSuccess() {
        return error == null;
    }

    /**
     * Message.
     *
     * @return the message value
     */
    public String message() {
        return message;
    }

    /**
     * Gets the value.
     *
     * @return the get value value
     */
    public Optional<T> getValue() {
        return Optional.ofNullable(data);
    }

    /**
     * Gets the error.
     *
     * @return the get error value
     */
    public Optional<GameError> getError() {
        return Optional.ofNullable(error);
    }
}
