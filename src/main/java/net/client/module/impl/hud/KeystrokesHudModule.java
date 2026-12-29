package net.client.module.impl.hud;

import net.client.Client;
import net.client.module.HUDModule;
import net.client.module.setting.BooleanSetting;
import net.client.module.setting.NumberSetting;
import net.client.util.CpsTracker;
import net.client.util.RenderUtil;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;

/**
 * Visual WASD + LMB/RMB + Spacebar keystrokes HUD with smooth framerate-independent fade transitions.
 */
public class KeystrokesHudModule extends HUDModule {

    private static final int KEY_SIZE = 20;
    private static final int GAP = 2;
    private static final int TOTAL_WIDTH = KEY_SIZE * 3 + GAP * 2;
    private static final int MOUSE_WIDTH = (TOTAL_WIDTH - GAP) / 2;
    private static final int MOUSE_HEIGHT = 20;
    private static final int SPACE_HEIGHT = 12;

    private final BooleanSetting showMouse = addSetting(
            new BooleanSetting("Mouse Buttons", "Show LMB and RMB tiles", true));
    private final BooleanSetting showCps = addSetting(
            new BooleanSetting("Show CPS", "Display CPS beneath LMB and RMB labels", true));
    private final BooleanSetting showSpace = addSetting(
            new BooleanSetting("Spacebar", "Show the Spacebar tile at the bottom", true));
    private final BooleanSetting chroma = addSetting(
            new BooleanSetting("Chroma", "Cycle label color with a smooth rainbow effect", false));
    private final BooleanSetting outline = addSetting(
            new BooleanSetting("Outline", "Draw crisp border outlines on each key", true));
    private final NumberSetting bgAlpha = addSetting(
            new NumberSetting("BG Opacity", "Idle key background opacity (0-255)", 140.0D, 20.0D, 255.0D, 5.0D));
    private final NumberSetting fadeSpeed = addSetting(
            new NumberSetting("Fade Speed", "Transition speed when keys press/release", 14.0D, 4.0D, 30.0D, 1.0D));

    // Smooth press transition states (0 = idle, 1 = fully pressed)
    private float wFade;
    private float aFade;
    private float sFade;
    private float dFade;
    private float lmbFade;
    private float rmbFade;
    private float spaceFade;

    private long lastFrameNanos = System.nanoTime();

    private int cachedLmbCps = -1;
    private int cachedRmbCps = -1;
    private String cachedLmbLabel = "0 CPS";
    private String cachedRmbLabel = "0 CPS";

    public KeystrokesHudModule() {
        super("Keystrokes", "WASD, LMB/RMB, and Spacebar overlay with smooth fade transitions",
                6, 48, TOTAL_WIDTH, KEY_SIZE * 2 + GAP * 2 + MOUSE_HEIGHT + GAP + SPACE_HEIGHT, true);
    }

    @Override
    public void render(ScaledResolution scaledResolution, float partialTicks) {
        long now = System.nanoTime();
        float dt = (float) (now - this.lastFrameNanos) / 1_000_000_000.0F;
        this.lastFrameNanos = now;
        if (dt < 0.0F) {
            dt = 0.0F;
        } else if (dt > 0.1F) {
            dt = 0.1F;
        }

        GameSettings gs = mc.gameSettings;
        float speed = this.fadeSpeed.getFloat();

        this.wFade = stepFade(this.wFade, gs.keyBindForward.isKeyDown(), dt, speed);
        this.aFade = stepFade(this.aFade, gs.keyBindLeft.isKeyDown(), dt, speed);
        this.sFade = stepFade(this.sFade, gs.keyBindBack.isKeyDown(), dt, speed);
        this.dFade = stepFade(this.dFade, gs.keyBindRight.isKeyDown(), dt, speed);
        this.lmbFade = stepFade(this.lmbFade, gs.keyBindAttack.isKeyDown(), dt, speed);
        this.rmbFade = stepFade(this.rmbFade, gs.keyBindUseItem.isKeyDown(), dt, speed);
        this.spaceFade = stepFade(this.spaceFade, gs.keyBindJump.isKeyDown(), dt, speed);

        CpsTracker tracker = Client.getInstance().getCpsTracker();
        int lmbCps = tracker.getLeftCps();
        int rmbCps = tracker.getRightCps();

        drawKeys(lmbCps, rmbCps);
    }

    @Override
    public void renderDummy(ScaledResolution scaledResolution, float partialTicks) {
        this.wFade = 0.85F;
        this.aFade = 0.0F;
        this.sFade = 0.0F;
        this.dFade = 0.0F;
        this.lmbFade = 0.65F;
        this.rmbFade = 0.0F;
        this.spaceFade = 0.0F;
        drawKeys(11, 7);
    }

    private void drawKeys(int lmbCps, int rmbCps) {
        int x = getX();
        int y = getY();
        int curY = y;

        // Top row: W centered
        drawKeyTile(x + KEY_SIZE + GAP, curY, KEY_SIZE, KEY_SIZE, "W", null, this.wFade, 0L);
        curY += KEY_SIZE + GAP;

        // Middle row: A S D
        drawKeyTile(x, curY, KEY_SIZE, KEY_SIZE, "A", null, this.aFade, 150L);
        drawKeyTile(x + KEY_SIZE + GAP, curY, KEY_SIZE, KEY_SIZE, "S", null, this.sFade, 300L);
        drawKeyTile(x + (KEY_SIZE + GAP) * 2, curY, KEY_SIZE, KEY_SIZE, "D", null, this.dFade, 450L);
        curY += KEY_SIZE + GAP;

        // Mouse buttons: LMB / RMB
        if (this.showMouse.isEnabled()) {
            String lSub = null;
            String rSub = null;
            if (this.showCps.isEnabled()) {
                if (lmbCps != this.cachedLmbCps) {
                    this.cachedLmbCps = lmbCps;
                    this.cachedLmbLabel = lmbCps + " CPS";
                }
                if (rmbCps != this.cachedRmbCps) {
                    this.cachedRmbCps = rmbCps;
                    this.cachedRmbLabel = rmbCps + " CPS";
                }
                lSub = this.cachedLmbLabel;
                rSub = this.cachedRmbLabel;
            }
            drawKeyTile(x, curY, MOUSE_WIDTH, MOUSE_HEIGHT, "LMB", lSub, this.lmbFade, 600L);
            drawKeyTile(x + MOUSE_WIDTH + GAP, curY, TOTAL_WIDTH - MOUSE_WIDTH - GAP, MOUSE_HEIGHT, "RMB", rSub, this.rmbFade, 750L);
            curY += MOUSE_HEIGHT + GAP;
        }

        // Spacebar
        if (this.showSpace.isEnabled()) {
            drawSpaceTile(x, curY, TOTAL_WIDTH, SPACE_HEIGHT, this.spaceFade, 900L);
            curY += SPACE_HEIGHT;
        } else {
            curY -= GAP;
        }

        setDimensions(TOTAL_WIDTH, curY - y);
    }

    private void drawKeyTile(int x, int y, int w, int h, String label, String subLabel, float fade, long chromaOffset) {
        FontRenderer fr = mc.fontRendererObj;
        int idleBg = RenderUtil.withAlpha(0x0010131A, this.bgAlpha.getInt());
        int pressedBg = RenderUtil.withAlpha(0x00EAEFF8, Math.min(240, this.bgAlpha.getInt() + 70));
        int bgColor = RenderUtil.lerpColor(idleBg, pressedBg, fade);

        RenderUtil.drawRoundedRect(x, y, x + w, y + h, 2.5F, bgColor);
        if (this.outline.isEnabled()) {
            int borderColor = RenderUtil.lerpColor(0x40FFFFFF, 0xCC7AA2F7, fade);
            RenderUtil.drawRoundedOutline(x, y, x + w, y + h, 2.5F, 1.0F, borderColor);
        }

        int idleText = this.chroma.isEnabled() ? RenderUtil.chromaColor(chromaOffset, 0.75F, 1.0F) : 0xFFFFFFFF;
        int pressedText = 0xFF141821;
        int textColor = RenderUtil.lerpColor(idleText, pressedText, fade);
        boolean useShadow = fade < 0.5F;

        if (subLabel == null) {
            float tx = x + (w - fr.getStringWidth(label)) * 0.5F;
            float ty = y + (h - fr.FONT_HEIGHT) * 0.5F + 0.5F;
            fr.drawString(label, tx, ty, textColor, useShadow);
        } else {
            float labelY = y + 3.0F;
            float tx = x + (w - fr.getStringWidth(label)) * 0.5F;
            fr.drawString(label, tx, labelY, textColor, useShadow);

            float scale = 0.65F;
            int subColor = RenderUtil.lerpColor(0xCCCDD6F4, 0xFF282E3A, fade);
            float subW = fr.getStringWidth(subLabel) * scale;
            net.minecraft.client.renderer.GlStateManager.pushMatrix();
            net.minecraft.client.renderer.GlStateManager.translate(x + (w - subW) * 0.5F, y + 12.5F, 0.0F);
            net.minecraft.client.renderer.GlStateManager.scale(scale, scale, 1.0F);
            fr.drawString(subLabel, 0.0F, 0.0F, subColor, useShadow);
            net.minecraft.client.renderer.GlStateManager.popMatrix();
        }
    }

    private void drawSpaceTile(int x, int y, int w, int h, float fade, long chromaOffset) {
        int idleBg = RenderUtil.withAlpha(0x0010131A, this.bgAlpha.getInt());
        int pressedBg = RenderUtil.withAlpha(0x00EAEFF8, Math.min(240, this.bgAlpha.getInt() + 70));
        int bgColor = RenderUtil.lerpColor(idleBg, pressedBg, fade);

        RenderUtil.drawRoundedRect(x, y, x + w, y + h, 2.5F, bgColor);
        if (this.outline.isEnabled()) {
            int borderColor = RenderUtil.lerpColor(0x40FFFFFF, 0xCC7AA2F7, fade);
            RenderUtil.drawRoundedOutline(x, y, x + w, y + h, 2.5F, 1.0F, borderColor);
        }

        int idleBar = this.chroma.isEnabled() ? RenderUtil.chromaColor(chromaOffset, 0.75F, 1.0F) : 0xFFFFFFFF;
        int barColor = RenderUtil.lerpColor(idleBar, 0xFF141821, fade);
        float barMargin = 10.0F;
        float barY = y + h * 0.5F - 0.75F;
        RenderUtil.drawRect(x + barMargin, barY, x + w - barMargin, barY + 1.5F, barColor);
    }

    private static float stepFade(float current, boolean pressed, float dt, float speed) {
        float target = pressed ? 1.0F : 0.0F;
        float step = speed * dt;
        if (step > 1.0F) {
            step = 1.0F;
        }
        return current + (target - current) * step;
    }
}
