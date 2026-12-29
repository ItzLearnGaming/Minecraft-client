package net.client.event.impl;

import net.client.event.Event;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Fired each frame after the vanilla in-game overlay finishes rendering.
 * Reuses the {@link ScaledResolution} instance created by GuiIngame to avoid extra allocations.
 */
public final class Render2DEvent extends Event {

    public static final Render2DEvent INSTANCE = new Render2DEvent();

    private ScaledResolution scaledResolution;
    private float partialTicks;

    public Render2DEvent set(ScaledResolution scaledResolution, float partialTicks) {
        this.reset();
        this.scaledResolution = scaledResolution;
        this.partialTicks = partialTicks;
        return this;
    }

    public ScaledResolution getScaledResolution() {
        return this.scaledResolution;
    }

    public int getScaledWidth() {
        return this.scaledResolution.getScaledWidth();
    }

    public int getScaledHeight() {
        return this.scaledResolution.getScaledHeight();
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }
}
