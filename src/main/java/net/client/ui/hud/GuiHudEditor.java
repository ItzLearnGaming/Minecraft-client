package net.client.ui.hud;

import java.io.IOException;
import java.util.List;
import net.client.Client;
import net.client.module.HUDModule;
import net.client.util.RenderUtil;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;

/**
 * Interactive HUD layout editor.
 * Allows dragging any enabled {@link HUDModule} to a new screen position with
 * center alignment guides and saves positions automatically on close.
 */
public class GuiHudEditor extends GuiScreen {

    private static final int SNAP_THRESHOLD = 4;

    private final GuiScreen parent;
    private HUDModule draggingModule;
    private int dragOffsetX;
    private int dragOffsetY;

    public GuiHudEditor(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(1, this.width / 2 - 84, this.height - 28, 80, 20, "Reset All"));
        this.buttonList.add(new GuiButton(0, this.width / 2 + 4, this.height - 28, 80, 20, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            Client.getInstance().saveConfig();
            this.mc.displayGuiScreen(this.parent);
        } else if (button.id == 1) {
            List<HUDModule> huds = Client.getInstance().getModuleManager().getHudModules();
            for (int i = 0, size = huds.size(); i < size; i++) {
                huds.get(i).resetPosition();
            }
            Client.getInstance().saveConfig();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        // Subtle center guide crosshair lines
        int cx = this.width / 2;
        int cy = this.height / 2;
        RenderUtil.drawRect(cx - 0.5F, 0, cx + 0.5F, this.height, 0x337AA2F7);
        RenderUtil.drawRect(0, cy - 0.5F, this.width, cy + 0.5F, 0x337AA2F7);

        if (this.draggingModule != null) {
            int newX = mouseX - this.dragOffsetX;
            int newY = mouseY - this.dragOffsetY;

            // Snap to screen center horizontally / vertically
            int modCenterX = newX + this.draggingModule.getWidth() / 2;
            int modCenterY = newY + this.draggingModule.getHeight() / 2;
            if (Math.abs(modCenterX - cx) <= SNAP_THRESHOLD) {
                newX = cx - this.draggingModule.getWidth() / 2;
                RenderUtil.drawRect(cx - 0.5F, 0, cx + 0.5F, this.height, 0xAA7AA2F7);
            }
            if (Math.abs(modCenterY - cy) <= SNAP_THRESHOLD) {
                newY = cy - this.draggingModule.getHeight() / 2;
                RenderUtil.drawRect(0, cy - 0.5F, this.width, cy + 0.5F, 0xAA7AA2F7);
            }

            this.draggingModule.setPosition(newX, newY);
            this.draggingModule.clampToScreen(this.width, this.height);
        }

        ScaledResolution sr = new ScaledResolution(this.mc);
        List<HUDModule> huds = Client.getInstance().getModuleManager().getHudModules();
        for (int i = 0, size = huds.size(); i < size; i++) {
            HUDModule hud = huds.get(i);
            if (!hud.isToggled()) {
                continue;
            }
            hud.clampToScreen(this.width, this.height);
            hud.renderDummy(sr, partialTicks);

            boolean hovered = hud.isHovered(mouseX, mouseY) || hud == this.draggingModule;
            int outlineColor = hud == this.draggingModule ? 0xFF7AA2F7 : (hovered ? 0xCCFFFFFF : 0x55FFFFFF);
            int fillOverlay = hovered ? 0x227AA2F7 : 0x00000000;
            RenderUtil.drawBorderedRect(hud.getX() - 1, hud.getY() - 1,
                    hud.getX() + hud.getWidth() + 1, hud.getY() + hud.getHeight() + 1,
                    1.0F, fillOverlay, outlineColor);

            if (hovered) {
                String tag = hud.getName() + " (" + hud.getX() + ", " + hud.getY() + ")";
                this.fontRendererObj.drawStringWithShadow(tag, hud.getX(), Math.max(2, hud.getY() - 10), 0xFF7AA2F7);
            }
        }

        this.drawCenteredString(this.fontRendererObj, "HUD Edit Mode", cx, 10, 0xFFFFFFFF);
        this.drawCenteredString(this.fontRendererObj, "Drag elements to move  •  Right-click an element to reset", cx, 22, 0xFFA9B1D6);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        List<HUDModule> huds = Client.getInstance().getModuleManager().getHudModules();
        // Iterate in reverse so topmost drawn element is grabbed first
        for (int i = huds.size() - 1; i >= 0; i--) {
            HUDModule hud = huds.get(i);
            if (!hud.isToggled() || !hud.isHovered(mouseX, mouseY)) {
                continue;
            }
            if (mouseButton == 0) {
                this.draggingModule = hud;
                this.dragOffsetX = mouseX - hud.getX();
                this.dragOffsetY = mouseY - hud.getY();
                return;
            } else if (mouseButton == 1) {
                hud.resetPosition();
                return;
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (this.draggingModule != null) {
            this.draggingModule = null;
            Client.getInstance().saveConfig();
        }
    }

    @Override
    public void onGuiClosed() {
        this.draggingModule = null;
        Client.getInstance().saveConfig();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            this.mc.displayGuiScreen(this.parent);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
