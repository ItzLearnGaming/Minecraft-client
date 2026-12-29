package net.client.event;

/**
 * Base class for all client events.
 * Designed to be reusable so hot-path events (ticks, rendering, input) can be
 * dispatched without allocating objects every frame.
 */
public abstract class Event {

    private boolean cancelled;

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }

    public void reset() {
        this.cancelled = false;
    }
}
