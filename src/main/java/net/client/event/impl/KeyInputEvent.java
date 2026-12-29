package net.client.event.impl;

import net.client.event.Event;

/**
 * Fired when a key is pressed while no GUI screen is open.
 */
public final class KeyInputEvent extends Event {

    public static final KeyInputEvent INSTANCE = new KeyInputEvent();

    private int keyCode;

    public KeyInputEvent set(int keyCode) {
        this.reset();
        this.keyCode = keyCode;
        return this;
    }

    public int getKeyCode() {
        return this.keyCode;
    }
}
