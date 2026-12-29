package net.client.ui;

import java.io.IOException;
import net.client.Client;
import net.client.util.RenderUtil;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

/**
 * Placeholder screen for future Alt Manager / Microsoft account integration.
 */
public class GuiAltManagerPlaceholder extends GuiScreen {

    private final GuiScreen parent;

    public GuiAltManagerPlaceholder(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(0, this.width / 2 - 80, this.height / 2 + 34, 160, 20, "Back"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            this.mc.displayGuiScreen(this.parent);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        RenderUtil.drawGradientRect(0, 0, this.width, this.height, 0xFF0E1320, 0xFF1A2236);

        int cardW = 280;
        int cardH = 120;
        int cardX = (this.width - cardW) / 2;
        int cardY = (this.height - cardH) / 2 - 6;

        RenderUtil.drawRoundedRect(cardX, cardY, cardX + cardW, cardY + cardH, 6.0F, 0xCC121723);
        RenderUtil.drawRoundedOutline(cardX, cardY, cardX + cardW, cardY + cardH, 6.0F, 1.0F, 0x667AA2F7);

        this.drawCenteredString(this.fontRendererObj, Client.NAME + " Alt Manager", this.width / 2, cardY + 18, 0xFFFFFFFF);
        this.drawCenteredString(this.fontRendererObj, "Account switching coming soon.", this.width / 2, cardY + 38, 0xFFA9B1D6);

        String username = this.mc.getSession() != null ? this.mc.getSession().getUsername() : "Unknown";
        this.drawCenteredString(this.fontRendererObj, "Current Session: " + username, this.width / 2, cardY + 56, 0xFF7AA2F7);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            this.mc.displayGuiScreen(this.parent);
        }
    }
}
