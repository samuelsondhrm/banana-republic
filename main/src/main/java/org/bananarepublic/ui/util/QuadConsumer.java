package org.bananarepublic.ui.util;

/**
 * QuadConsumer represents the Quad consumer interface.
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
