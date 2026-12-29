package net.client.event;

/**
 * Typed listener interface for {@link EventBus}.
 * Using a direct interface instead of reflection keeps dispatch overhead minimal.
 */
@FunctionalInterface
public interface EventListener<T extends Event> {
    void onEvent(T event);
}
