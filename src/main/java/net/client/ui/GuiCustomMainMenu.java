package net.client.ui;

import java.io.IOException;
import net.client.Client;
import net.client.util.RenderUtil;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;

/**
 * Clean, modern replacement for {@link GuiMainMenu}.
 * Uses {@code assets/minecraft/client/background.png} if provided, otherwise falls back
 * seamlessly to the vanilla/OptiFine rotating panorama with a dark glass vignette.
 */
public class GuiCustomMainMenu extends GuiMainMenu {

    private static final ResourceLocation CUSTOM_BG = new ResourceLocation("client/background.png");
    private static final int BTN_WIDTH = 176;
    private static final int BTN_HEIGHT = 22;
    private static final int BTN_GAP = 6;

    private static final int ACCENT_COLOR = 0xFF7AA2F7;
    private static final int CARD_BG = 0x9910141F;
    private static final int CARD_BORDER = 0x44FFFFFF;
    private static final int BTN_BG = 0xAA1A2030;
    private static final int BTN_BG_HOVER = 0xEE2B3858;
    private static final int BTN_BORDER = 0x44FFFFFF;
    private static final int BTN_BORDER_HOVER = 0xDD7AA2F7;

    private boolean checkedCustomBg;
    private boolean hasCustomBg;

    private final MenuButton[] menuButtons = new MenuButton[]{
            new MenuButton(1, "Singleplayer"),
            new MenuButton(2, "Multiplayer"),
            new MenuButton(3, "Alt Manager"),
            new MenuButton(4, "Settings"),
            new MenuButton(5, "Quit Game")
    };

    private static final class MenuButton {
        final int id;
        final String label;
        int x;
        int y;
        int width;
        int height;
        float hoverFade;

        MenuButton(int id, String label) {
            this.id = id;
            this.label = label;
        }

        boolean isHovered(int mouseX, int mouseY) {
            return mouseX >= this.x && mouseX <= this.x + this.width
                    && mouseY >= this.y && mouseY <= this.y + this.height;
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        // Clear vanilla GuiButtons so only our modern layout is drawn and interactive
        this.buttonList.clear();

        if (!this.checkedCustomBg) {
            this.checkedCustomBg = true;
            try {
                IResource res = this.mc.getResourceManager().getResource(CUSTOM_BG);
                this.hasCustomBg = res != null;
            } catch (IOException ignored) {
                this.hasCustomBg = false;
            }
        }

        layoutButtons();
    }

    private void layoutButtons() {
        int totalBtnHeight = this.menuButtons.length * BTN_HEIGHT + (this.menuButtons.length - 1) * BTN_GAP;
        int startX = (this.width - BTN_WIDTH) / 2;
        int startY = (this.height - totalBtnHeight) / 2 + 16;

        for (int i = 0; i < this.menuButtons.length; i++) {
            MenuButton btn = this.menuButtons[i];
            btn.x = startX;
            btn.y = startY + i * (BTN_HEIGHT + BTN_GAP);
            btn.width = BTN_WIDTH;
            btn.height = BTN_HEIGHT;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (this.hasCustomBg) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(CUSTOM_BG);
            Gui.drawModalRectWithCustomSizedTexture(0, 0, 0.0F, 0.0F, this.width, this.height, this.width, this.height);
        } else {
            GlStateManager.disableAlpha();
            this.renderSkybox(mouseX, mouseY, partialTicks);
            GlStateManager.enableAlpha();
        }

        // Subtle dark atmospheric gradient overlay for contrast
        RenderUtil.drawGradientRect(0, 0, this.width, this.height, 0x660B0F1A, 0xAA0A0D16);

        int totalBtnHeight = this.menuButtons.length * BTN_HEIGHT + (this.menuButtons.length - 1) * BTN_GAP;
        int panelW = BTN_WIDTH + 44;
        int panelH = totalBtnHeight + 76;
        int panelX = (this.width - panelW) / 2;
        int panelY = (this.height - totalBtnHeight) / 2 - 42;

        // Glass card behind title and buttons
        RenderUtil.drawRoundedRect(panelX, panelY, panelX + panelW, panelY + panelH, 8.0F, CARD_BG);
        RenderUtil.drawRoundedOutline(panelX, panelY, panelX + panelW, panelY + panelH, 8.0F, 1.0F, CARD_BORDER);

        // Client Title
        GlStateManager.pushMatrix();
        float titleScale = 2.0F;
        String title = Client.NAME;
        float titleW = this.fontRendererObj.getStringWidth(title) * titleScale;
        GlStateManager.translate((this.width - titleW) * 0.5F, panelY + 18.0F, 0.0F);
        GlStateManager.scale(titleScale, titleScale, 1.0F);
        this.fontRendererObj.drawStringWithShadow(title, 0.0F, 0.0F, 0xFFFFFFFF);
        GlStateManager.popMatrix();

        // Accent underline beneath title
        int lineHalf = 28;
        RenderUtil.drawRect(this.width / 2 - lineHalf, panelY + 40, this.width / 2 + lineHalf, panelY + 41.5F, ACCENT_COLOR);

        // Subtitle
        this.drawCenteredString(this.fontRendererObj,
                "Minecraft " + Client.MC_VERSION + "  •  v" + Client.VERSION,
                this.width / 2, panelY + 46, 0xFFA9B1D6);

        // Modern rounded buttons with smooth hover fade
        for (int i = 0; i < this.menuButtons.length; i++) {
            MenuButton btn = this.menuButtons[i];
            boolean hovered = btn.isHovered(mouseX, mouseY);
            btn.hoverFade += ((hovered ? 1.0F : 0.0F) - btn.hoverFade) * 0.25F;

            int bg = RenderUtil.lerpColor(BTN_BG, BTN_BG_HOVER, btn.hoverFade);
            int border = RenderUtil.lerpColor(BTN_BORDER, BTN_BORDER_HOVER, btn.hoverFade);
            if (btn.id == 5 && hovered) {
                border = 0xDDF7768E;
                bg = 0xDD44202A;
            }

            RenderUtil.drawRoundedRect(btn.x, btn.y, btn.x + btn.width, btn.y + btn.height, 4.0F, bg);
            RenderUtil.drawRoundedOutline(btn.x, btn.y, btn.x + btn.width, btn.y + btn.height, 4.0F, 1.0F, border);

            int textColor = RenderUtil.lerpColor(0xFFE0E5F5, 0xFFFFFFFF, btn.hoverFade);
            float ty = btn.y + (btn.height - this.fontRendererObj.FONT_HEIGHT) * 0.5F + 0.5F;
            this.fontRendererObj.drawStringWithShadow(
                    btn.label,
                    btn.x + (btn.width - this.fontRendererObj.getStringWidth(btn.label)) * 0.5F,
                    ty,
                    textColor
            );
        }

        // Clean footer branding
        String leftFooter = Client.NAME + " " + Client.VERSION + " (MC " + Client.MC_VERSION + ")";
        String rightFooter = "Not affiliated with Mojang AB";
        this.fontRendererObj.drawStringWithShadow(leftFooter, 6, this.height - 14, 0xAAFFFFFF);
        this.fontRendererObj.drawStringWithShadow(rightFooter,
                this.width - this.fontRendererObj.getStringWidth(rightFooter) - 6, this.height - 14, 0x88FFFFFF);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton != 0) {
            return;
        }
        for (int i = 0; i < this.menuButtons.length; i++) {
            MenuButton btn = this.menuButtons[i];
            if (btn.isHovered(mouseX, mouseY)) {
                handleButtonClick(btn.id);
                return;
            }
        }
    }

    private void handleButtonClick(int id) {
        switch (id) {
            case 1:
                this.mc.displayGuiScreen(new GuiSelectWorld(this));
                break;
            case 2:
                this.mc.displayGuiScreen(new GuiMultiplayer(this));
                break;
            case 3:
                this.mc.displayGuiScreen(new GuiAltManagerPlaceholder(this));
                break;
            case 4:
                this.mc.displayGuiScreen(new GuiOptions(this, this.mc.gameSettings));
                break;
            case 5:
                this.mc.shutdown();
                break;
            default:
                break;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        // Ignore ESC on the main menu so players don't dismiss it accidentally
    }
}
