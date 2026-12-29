package net.client.module.impl.hud;

import net.client.Client;
import net.client.module.HUDModule;
import net.client.module.setting.BooleanSetting;
import net.client.module.setting.ModeSetting;
import net.client.module.setting.NumberSetting;
import net.client.util.CpsTracker;
import net.client.util.RenderUtil;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Clean, customizable LMB / RMB CPS counter HUD overlay backed by {@link CpsTracker}.
 */
public class CpsHudModule extends HUDModule {

    private final ModeSetting displayMode = addSetting(
            new ModeSetting("Mode", "Which mouse buttons to show", "LMB | RMB", "LMB | RMB", "LMB Only", "RMB Only"));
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

    private int cachedLeft = -1;
    private int cachedRight = -1;
    private String cachedMode = "";
    private String cachedText = "0 | 0 CPS";

    public CpsHudModule() {
        super("CPS", "Displays your left and right clicks per second", 6, 26, 62, 16, true);
    }

    @Override
    public void render(ScaledResolution scaledResolution, float partialTicks) {
        CpsTracker tracker = Client.getInstance().getCpsTracker();
        int left = tracker.getLeftCps();
        int right = tracker.getRightCps();
        renderText(left, right);
    }

    @Override
    public void renderDummy(ScaledResolution scaledResolution, float partialTicks) {
        renderText(12, 8);
    }

    private void renderText(int left, int right) {
        FontRenderer fr = mc.fontRendererObj;
        String mode = this.displayMode.getValue();

        if (left != this.cachedLeft || right != this.cachedRight || !mode.equals(this.cachedMode)) {
            this.cachedLeft = left;
            this.cachedRight = right;
            this.cachedMode = mode;
            if ("LMB Only".equals(mode)) {
                this.cachedText = left + " CPS";
            } else if ("RMB Only".equals(mode)) {
                this.cachedText = right + " CPS";
            } else {
                this.cachedText = left + " | " + right + " CPS";
            }
        }

        int padX = 5;
        int padY = 4;
        int textWidth = fr.getStringWidth(this.cachedText);
        int w = Math.max(52, textWidth + padX * 2);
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

        int textColor = this.chroma.isEnabled() ? RenderUtil.chromaColor(350L, 0.7F, 1.0F) : 0xFFFFFFFF;
        float textX = x + (w - textWidth) * 0.5F;
        float textY = y + padY;
        fr.drawString(this.cachedText, textX, textY, textColor, this.shadow.isEnabled());
    }
}
