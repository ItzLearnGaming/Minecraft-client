package net.client.module.impl.hud;

import net.client.module.HUDModule;
import net.client.module.setting.BooleanSetting;
import net.client.module.setting.ModeSetting;
import net.client.module.setting.NumberSetting;
import net.client.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Clean, customizable FPS counter HUD overlay.
 */
public class FpsHudModule extends HUDModule {

    private final ModeSetting format = addSetting(
            new ModeSetting("Format", "Label format for the FPS readout", "FPS: 0", "FPS: 0", "0 FPS", "[0 FPS]"));
    private final BooleanSetting background = addSetting(
            new BooleanSetting("Background", "Draw a translucent rounded backdrop", true));
    private final BooleanSetting border = addSetting(
            new BooleanSetting("Border", "Draw a subtle outline around the badge", true));
    private final BooleanSetting chroma = addSetting(
            new BooleanSetting("Chroma", "Cycle text color with a smooth rainbow effect", false));
    private final BooleanSetting shadow = addSetting(
            new BooleanSetting("Text Shadow", "Render drop shadow beneath text", true));
    private final NumberSetting bgAlpha = addSetting(
            new NumberSetting("BG Opacity", "Background opacity (0-255)", 140.0D, 0.0D, 255.0D, 5.0D));

    private int cachedFps = -1;
    private String cachedFormat = "";
    private String cachedText = "FPS: 0";

    public FpsHudModule() {
        super("FPS", "Displays your current frames per second", 6, 6, 56, 16, true);
    }

    @Override
    public void render(ScaledResolution scaledResolution, float partialTicks) {
        FontRenderer fr = mc.fontRendererObj;
        int fps = Minecraft.getDebugFPS();
        String fmt = this.format.getValue();

        // Only build a new string when the FPS value or format actually changes
        if (fps != this.cachedFps || !fmt.equals(this.cachedFormat)) {
            this.cachedFps = fps;
            this.cachedFormat = fmt;
            if ("0 FPS".equals(fmt)) {
                this.cachedText = fps + " FPS";
            } else if ("[0 FPS]".equals(fmt)) {
                this.cachedText = "[" + fps + " FPS]";
            } else {
                this.cachedText = "FPS: " + fps;
            }
        }

        int padX = 5;
        int padY = 4;
        int textWidth = fr.getStringWidth(this.cachedText);
        int w = Math.max(46, textWidth + padX * 2);
        int h = fr.FONT_HEIGHT + padY * 2 - 1;
        setDimensions(w, h);

        int x = getX();
        int y = getY();

        if (this.background.isEnabled()) {
            int bgColor = RenderUtil.withAlpha(0x0010131A, this.bgAlpha.getInt());
            RenderUtil.drawRoundedRect(x, y, x + w, y + h, 3.0F, bgColor);
        }
        if (this.border.isEnabled()) {
            RenderUtil.drawRoundedOutline(x, y, x + w, y + h, 3.0F, 1.0F, 0x55FFFFFF);
        }

        int textColor = this.chroma.isEnabled() ? RenderUtil.chromaColor(0L, 0.7F, 1.0F) : 0xFFFFFFFF;
        float textX = x + (w - textWidth) * 0.5F;
        float textY = y + padY;
        fr.drawString(this.cachedText, textX, textY, textColor, this.shadow.isEnabled());
    }
}
