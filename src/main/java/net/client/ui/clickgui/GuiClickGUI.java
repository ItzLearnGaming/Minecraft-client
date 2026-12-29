package net.client.ui.clickgui;

import java.io.IOException;
import java.util.List;
import net.client.Client;
import net.client.module.Category;
import net.client.module.Module;
import net.client.module.setting.BooleanSetting;
import net.client.module.setting.ModeSetting;
import net.client.module.setting.NumberSetting;
import net.client.module.setting.Setting;
import net.client.ui.hud.GuiHudEditor;
import net.client.util.RenderUtil;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

/**
 * Clean, category-based ClickGUI triggered by Right Shift.
 * Supports toggling modules, inline setting editing (Boolean, Number slider, Mode),
 * keybind rebinding, and launching {@link GuiHudEditor}.
 */
public class GuiClickGUI extends GuiScreen {

    private static final int WINDOW_W = 460;
    private static final int WINDOW_H = 260;
    private static final int SIDEBAR_W = 104;
    private static final int HEADER_H = 30;
    private static final int MODULE_CARD_H = 28;
    private static final int SETTING_ROW_H = 20;

    private static final int BG_WINDOW = 0xEE111520;
    private static final int BG_SIDEBAR = 0xFF0C1018;
    private static final int BG_CARD = 0xFF171C2B;
    private static final int BG_CARD_ENABLED = 0xFF1F2740;
    private static final int ACCENT = 0xFF7AA2F7;
    private static final int BORDER = 0x44FFFFFF;
    private static final int TEXT_MAIN = 0xFFFFFFFF;
    private static final int TEXT_MUTED = 0xFF9AA5CE;

    private Category selectedCategory = Category.HUD;
    private Module expandedModule;
    private Module bindingModule;
    private NumberSetting draggingSlider;
    private int sliderX;
    private int sliderW;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        RenderUtil.drawRect(0, 0, this.width, this.height, 0x66000000);

        int winX = (this.width - WINDOW_W) / 2;
        int winY = (this.height - WINDOW_H) / 2;

        // Outer window
        RenderUtil.drawRoundedRect(winX, winY, winX + WINDOW_W, winY + WINDOW_H, 6.0F, BG_WINDOW);
        RenderUtil.drawRoundedOutline(winX, winY, winX + WINDOW_W, winY + WINDOW_H, 6.0F, 1.0F, BORDER);

        // Sidebar background
        RenderUtil.drawRoundedRect(winX, winY, winX + SIDEBAR_W, winY + WINDOW_H, 6.0F, BG_SIDEBAR);
        RenderUtil.drawRect(winX + SIDEBAR_W - 4, winY, winX + SIDEBAR_W, winY + WINDOW_H, BG_SIDEBAR);
        RenderUtil.drawRect(winX + SIDEBAR_W, winY, winX + SIDEBAR_W + 1, winY + WINDOW_H, 0x22FFFFFF);

        // Brand header in sidebar
        this.fontRendererObj.drawStringWithShadow(Client.NAME, winX + 12, winY + 11, TEXT_MAIN);
        RenderUtil.drawRect(winX + 12, winY + 24, winX + SIDEBAR_W - 12, winY + 25.5F, ACCENT);

        // Category tabs
        Category[] categories = Category.values();
        int catY = winY + HEADER_H + 10;
        for (int i = 0; i < categories.length; i++) {
            Category cat = categories[i];
            boolean selected = cat == this.selectedCategory;
            boolean hovered = isInside(mouseX, mouseY, winX + 8, catY, SIDEBAR_W - 16, 22);
            if (selected) {
                RenderUtil.drawRoundedRect(winX + 8, catY, winX + SIDEBAR_W - 8, catY + 22, 4.0F, 0xFF202A44);
                RenderUtil.drawRect(winX + 8, catY + 4, winX + 10, catY + 18, ACCENT);
            } else if (hovered) {
                RenderUtil.drawRoundedRect(winX + 8, catY, winX + SIDEBAR_W - 8, catY + 22, 4.0F, 0x44FFFFFF);
            }
            int color = selected ? TEXT_MAIN : TEXT_MUTED;
            this.fontRendererObj.drawStringWithShadow(cat.getDisplayName(), winX + 18, catY + 7, color);
            catY += 26;
        }

        // "Edit HUD" button pinned at bottom of sidebar
        int hudBtnX = winX + 8;
        int hudBtnY = winY + WINDOW_H - 30;
        int hudBtnW = SIDEBAR_W - 16;
        int hudBtnH = 22;
        boolean hudHovered = isInside(mouseX, mouseY, hudBtnX, hudBtnY, hudBtnW, hudBtnH);
        RenderUtil.drawRoundedRect(hudBtnX, hudBtnY, hudBtnX + hudBtnW, hudBtnY + hudBtnH, 4.0F,
                hudHovered ? 0xFF5D84DF : ACCENT);
        String editLabel = "Edit HUD";
        this.fontRendererObj.drawStringWithShadow(editLabel,
                hudBtnX + (hudBtnW - this.fontRendererObj.getStringWidth(editLabel)) * 0.5F,
                hudBtnY + 7, 0xFF0E121B);

        // Content header
        int contentX = winX + SIDEBAR_W + 14;
        int contentW = WINDOW_W - SIDEBAR_W - 28;
        this.fontRendererObj.drawStringWithShadow(this.selectedCategory.getDisplayName(), contentX, winY + 11, TEXT_MAIN);
        String hint = this.bindingModule != null
                ? "Press a key for " + this.bindingModule.getName() + " (ESC clears)"
                : "LMB: Toggle  •  RMB: Settings";
        this.fontRendererObj.drawStringWithShadow(hint,
                contentX + contentW - this.fontRendererObj.getStringWidth(hint),
                winY + 11, this.bindingModule != null ? ACCENT : TEXT_MUTED);
        RenderUtil.drawRect(winX + SIDEBAR_W + 1, winY + HEADER_H, winX + WINDOW_W, winY + HEADER_H + 1, 0x22FFFFFF);

        // Update active slider drag
        if (this.draggingSlider != null && this.sliderW > 0) {
            double progress = (double) (mouseX - this.sliderX) / (double) this.sliderW;
            this.draggingSlider.setNormalized(progress);
        }

        // Render modules for the selected category
        List<Module> modules = Client.getInstance().getModuleManager().getModulesByCategory(this.selectedCategory);
        int curY = winY + HEADER_H + 10;
        if (modules.isEmpty()) {
            this.drawCenteredString(this.fontRendererObj, "No modules in this category yet.",
                    contentX + contentW / 2, curY + 60, TEXT_MUTED);
        } else {
            for (int i = 0, size = modules.size(); i < size; i++) {
                Module module = modules.get(i);
                curY = drawModuleCard(module, contentX, curY, contentW, mouseX, mouseY);
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private int drawModuleCard(Module module, int x, int y, int w, int mouseX, int mouseY) {
        boolean expanded = module == this.expandedModule && module.hasSettings();
        int cardH = MODULE_CARD_H;
        if (expanded) {
            cardH += module.getSettings().size() * SETTING_ROW_H + 6;
        }

        int bg = module.isToggled() ? BG_CARD_ENABLED : BG_CARD;
        RenderUtil.drawRoundedRect(x, y, x + w, y + cardH, 4.0F, bg);
        RenderUtil.drawRoundedOutline(x, y, x + w, y + cardH, 4.0F, 1.0F,
                module.isToggled() ? 0x887AA2F7 : 0x28FFFFFF);

        // Module name & description
        this.fontRendererObj.drawStringWithShadow(module.getName(), x + 10, y + 6,
                module.isToggled() ? TEXT_MAIN : TEXT_MUTED);
        this.fontRendererObj.drawString(module.getDescription(), x + 10, y + 16, 0xFF7B85A8);

        // Toggle pill on the right
        int pillW = 28;
        int pillH = 12;
        int pillX = x + w - pillW - 10;
        int pillY = y + 8;
        RenderUtil.drawRoundedRect(pillX, pillY, pillX + pillW, pillY + pillH, 6.0F,
                module.isToggled() ? ACCENT : 0xFF2B3245);
        int knobX = module.isToggled() ? pillX + pillW - 10 : pillX + 2;
        RenderUtil.drawRoundedRect(knobX, pillY + 2, knobX + 8, pillY + 10, 4.0F, 0xFFFFFFFF);

        // Keybind badge
        String keyLabel = this.bindingModule == module ? "..." : module.getKeyName();
        int keyW = Math.max(26, this.fontRendererObj.getStringWidth(keyLabel) + 10);
        int keyX = pillX - keyW - 8;
        int keyY = y + 7;
        boolean keyHovered = isInside(mouseX, mouseY, keyX, keyY, keyW, 14);
        RenderUtil.drawRoundedRect(keyX, keyY, keyX + keyW, keyY + 14, 3.0F,
                keyHovered || this.bindingModule == module ? 0xFF334066 : 0xFF101420);
        this.fontRendererObj.drawString(keyLabel,
                keyX + (keyW - this.fontRendererObj.getStringWidth(keyLabel)) / 2,
                keyY + 3, 0xFFCDD6F4);

        if (expanded) {
            RenderUtil.drawRect(x + 8, y + MODULE_CARD_H, x + w - 8, y + MODULE_CARD_H + 1, 0x22FFFFFF);
            int rowY = y + MODULE_CARD_H + 4;
            List<Setting<?>> settings = module.getSettings();
            for (int i = 0, size = settings.size(); i < size; i++) {
                Setting<?> setting = settings.get(i);
                drawSettingRow(setting, x + 12, rowY, w - 24, mouseX, mouseY);
                rowY += SETTING_ROW_H;
            }
        }

        return y + cardH + 6;
    }

    private void drawSettingRow(Setting<?> setting, int x, int y, int w, int mouseX, int mouseY) {
        this.fontRendererObj.drawString(setting.getName(), x, y + 6, 0xFFD0D8F0);

        if (setting instanceof BooleanSetting) {
            BooleanSetting bool = (BooleanSetting) setting;
            int boxSize = 12;
            int boxX = x + w - boxSize;
            int boxY = y + 4;
            RenderUtil.drawRoundedRect(boxX, boxY, boxX + boxSize, boxY + boxSize, 2.5F,
                    bool.isEnabled() ? ACCENT : 0xFF2B3245);
            if (bool.isEnabled()) {
                RenderUtil.drawRect(boxX + 3, boxY + 3, boxX + boxSize - 3, boxY + boxSize - 3, 0xFF0E121B);
            }
        } else if (setting instanceof NumberSetting) {
            NumberSetting num = (NumberSetting) setting;
            String val = num.getDisplayValue();
            int valW = this.fontRendererObj.getStringWidth(val);
            this.fontRendererObj.drawString(val, x + w - valW, y + 6, ACCENT);

            int trackW = 100;
            int trackX = x + w - valW - trackW - 10;
            int trackY = y + 9;
            RenderUtil.drawRoundedRect(trackX, trackY, trackX + trackW, trackY + 3, 1.5F, 0xFF2B3245);
            int fillW = (int) (trackW * num.getNormalized());
            if (fillW > 0) {
                RenderUtil.drawRoundedRect(trackX, trackY, trackX + fillW, trackY + 3, 1.5F, ACCENT);
            }
            int knobX = trackX + fillW - 3;
            RenderUtil.drawRoundedRect(knobX, trackY - 2, knobX + 6, trackY + 5, 3.0F, 0xFFFFFFFF);
        } else if (setting instanceof ModeSetting) {
            ModeSetting mode = (ModeSetting) setting;
            String val = mode.getValue();
            int boxW = Math.max(54, this.fontRendererObj.getStringWidth(val) + 12);
            int boxX = x + w - boxW;
            int boxY = y + 3;
            boolean hovered = isInside(mouseX, mouseY, boxX, boxY, boxW, 14);
            RenderUtil.drawRoundedRect(boxX, boxY, boxX + boxW, boxY + 14, 3.0F,
                    hovered ? 0xFF334066 : 0xFF101420);
            this.fontRendererObj.drawString(val,
                    boxX + (boxW - this.fontRendererObj.getStringWidth(val)) / 2,
                    boxY + 3, ACCENT);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        int winX = (this.width - WINDOW_W) / 2;
        int winY = (this.height - WINDOW_H) / 2;

        // Category tabs
        Category[] categories = Category.values();
        int catY = winY + HEADER_H + 10;
        for (int i = 0; i < categories.length; i++) {
            if (mouseButton == 0 && isInside(mouseX, mouseY, winX + 8, catY, SIDEBAR_W - 16, 22)) {
                this.selectedCategory = categories[i];
                this.expandedModule = null;
                this.bindingModule = null;
                return;
            }
            catY += 26;
        }

        // "Edit HUD" button
        int hudBtnX = winX + 8;
        int hudBtnY = winY + WINDOW_H - 30;
        if (mouseButton == 0 && isInside(mouseX, mouseY, hudBtnX, hudBtnY, SIDEBAR_W - 16, 22)) {
            this.mc.displayGuiScreen(new GuiHudEditor(this));
            return;
        }

        // Module cards & inline settings
        int contentX = winX + SIDEBAR_W + 14;
        int contentW = WINDOW_W - SIDEBAR_W - 28;
        int curY = winY + HEADER_H + 10;
        List<Module> modules = Client.getInstance().getModuleManager().getModulesByCategory(this.selectedCategory);

        for (int i = 0, size = modules.size(); i < size; i++) {
            Module module = modules.get(i);
            boolean expanded = module == this.expandedModule && module.hasSettings();
            int cardH = MODULE_CARD_H + (expanded ? module.getSettings().size() * SETTING_ROW_H + 6 : 0);

            // Keybind badge hit check
            int pillX = contentX + contentW - 28 - 10;
            String keyLabel = this.bindingModule == module ? "..." : module.getKeyName();
            int keyW = Math.max(26, this.fontRendererObj.getStringWidth(keyLabel) + 10);
            int keyX = pillX - keyW - 8;
            int keyY = curY + 7;

            if (mouseButton == 0 && isInside(mouseX, mouseY, keyX, keyY, keyW, 14)) {
                this.bindingModule = (this.bindingModule == module) ? null : module;
                return;
            }

            // Header row toggle / expand
            if (isInside(mouseX, mouseY, contentX, curY, contentW, MODULE_CARD_H)) {
                if (mouseButton == 0) {
                    module.toggle();
                    this.bindingModule = null;
                } else if (mouseButton == 1 && module.hasSettings()) {
                    this.expandedModule = expanded ? null : module;
                }
                return;
            }

            // Settings rows
            if (expanded) {
                int rowY = curY + MODULE_CARD_H + 4;
                List<Setting<?>> settings = module.getSettings();
                for (int s = 0, sSize = settings.size(); s < sSize; s++) {
                    Setting<?> setting = settings.get(s);
                    if (isInside(mouseX, mouseY, contentX + 12, rowY, contentW - 24, SETTING_ROW_H)) {
                        handleSettingClick(setting, contentX + 12, contentW - 24, mouseX, mouseButton);
                        return;
                    }
                    rowY += SETTING_ROW_H;
                }
            }

            curY += cardH + 6;
        }
    }

    private void handleSettingClick(Setting<?> setting, int rowX, int rowW, int mouseX, int mouseButton) {
        if (setting instanceof BooleanSetting && mouseButton == 0) {
            ((BooleanSetting) setting).toggle();
        } else if (setting instanceof ModeSetting) {
            ModeSetting mode = (ModeSetting) setting;
            if (mouseButton == 0) {
                mode.cycleForward();
            } else if (mouseButton == 1) {
                mode.cycleBackward();
            }
        } else if (setting instanceof NumberSetting && mouseButton == 0) {
            NumberSetting num = (NumberSetting) setting;
            int valW = this.fontRendererObj.getStringWidth(num.getDisplayValue());
            this.sliderW = 100;
            this.sliderX = rowX + rowW - valW - this.sliderW - 10;
            this.draggingSlider = num;
            double progress = (double) (mouseX - this.sliderX) / (double) this.sliderW;
            num.setNormalized(progress);
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        this.draggingSlider = null;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.bindingModule != null) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_DELETE || keyCode == Keyboard.KEY_BACK) {
                this.bindingModule.setKeyCode(Keyboard.KEY_NONE);
            } else {
                this.bindingModule.setKeyCode(keyCode);
            }
            this.bindingModule = null;
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Client.CLICK_GUI_KEY) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    public void onGuiClosed() {
        this.draggingSlider = null;
        this.bindingModule = null;
        Client.getInstance().saveConfig();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static boolean isInside(int mouseX, int mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
    }
}
