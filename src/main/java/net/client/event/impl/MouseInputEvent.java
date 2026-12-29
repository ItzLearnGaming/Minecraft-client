package net.client.event.impl;

import net.client.event.Event;

/**
 * Fired when a mouse button is pressed while no GUI screen is open.
 * Button 0 = left click, 1 = right click, 2 = middle click.
 */
public final class MouseInputEvent extends Event {

    public static final MouseInputEvent INSTANCE = new MouseInputEvent();

    private int button;

    public MouseInputEvent set(int button) {
        this.reset();
        this.button = button;
        return this;
    }

    public int getButton() {
        return this.button;
    }
}
