package org.bananarepublic.ui.util;

/**
 * QuadConsumer represents the Quad consumer interface.
 *
 * @param <T> the first argument type
 * @param <U> the second argument type
 * @param <V> the third argument type
 * @param <W> the fourth argument type
 */
@FunctionalInterface
public interface QuadConsumer<T, U, V, W> {
    /**
     * Accept.
     *
     * @param t the t
     * @param u the u
     * @param v the v
     * @param w the w
     */
    void accept(T t, U u, V v, W w);
}
