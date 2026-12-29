package net.client.event.impl;

import net.client.event.Event;

/**
 * Fired once per Minecraft client tick (PRE at start of runTick, POST at end).
 */
public final class TickEvent extends Event {

    public enum Phase {
        PRE,
        POST
    }

    public static final TickEvent INSTANCE = new TickEvent();

    private Phase phase = Phase.PRE;

    public TickEvent set(Phase phase) {
        this.reset();
        this.phase = phase;
        return this;
    }

    public Phase getPhase() {
        return this.phase;
    }
}
