package net.client.module;

import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

/**
 * Base class for draggable HUD overlay modules.
 * Screen X/Y coordinates are persisted in the client JSON config.
 */
public abstract class HUDModule extends Module {

    private int x;
    private int y;
    private final int defaultX;
    private final int defaultY;
    private int width;
    private int height;

    protected HUDModule(String name, String description, int defaultX, int defaultY, int width, int height) {
        this(name, description, defaultX, defaultY, width, height, true);
    }

    protected HUDModule(String name, String description, int defaultX, int defaultY,
                        int width, int height, boolean defaultEnabled) {
        super(name, description, Category.HUD, Keyboard.KEY_NONE, defaultEnabled);
        this.defaultX = defaultX;
        this.defaultY = defaultY;
        this.x = defaultX;
        this.y = defaultY;
        this.width = width;
        this.height = height;
    }

    public abstract void render(ScaledResolution scaledResolution, float partialTicks);

    /**
     * Renders a preview inside the HUD Editor. Subclasses can override if live values
     * might be zero or empty while editing.
     */
    public void renderDummy(ScaledResolution scaledResolution, float partialTicks) {
        render(scaledResolution, partialTicks);
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getDefaultX() {
        return this.defaultX;
    }

    public int getDefaultY() {
        return this.defaultY;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void resetPosition() {
        this.x = this.defaultX;
        this.y = this.defaultY;
    }

    public void clampToScreen(int screenWidth, int screenHeight) {
        int maxX = Math.max(0, screenWidth - this.width);
        int maxY = Math.max(0, screenHeight - this.height);
        if (this.x < 0) {
            this.x = 0;
        } else if (this.x > maxX) {
            this.x = maxX;
        }
        if (this.y < 0) {
            this.y = 0;
        } else if (this.y > maxY) {
            this.y = maxY;
        }
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    protected void setDimensions(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= this.x && mouseX <= this.x + this.width
                && mouseY >= this.y && mouseY <= this.y + this.height;
    }
}
