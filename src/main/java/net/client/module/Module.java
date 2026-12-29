package net.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.client.Client;
import net.client.module.setting.Setting;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

/**
 * Base class for all client modules.
 */
public abstract class Module {

    protected static final Minecraft mc = Minecraft.getMinecraft();

    private final String name;
    private final String description;
    private final Category category;
    private int keyCode;
    private boolean toggled;

    private final List<Setting<?>> settings = new ArrayList<Setting<?>>();
    private final List<Setting<?>> settingsView = Collections.unmodifiableList(this.settings);

    protected Module(String name, String description, Category category) {
        this(name, description, category, Keyboard.KEY_NONE, false);
    }

    protected Module(String name, String description, Category category, int defaultKey, boolean defaultEnabled) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keyCode = defaultKey;
        this.toggled = defaultEnabled;
    }

    protected final <T extends Setting<?>> T addSetting(T setting) {
        this.settings.add(setting);
        return setting;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public Category getCategory() {
        return this.category;
    }

    public int getKeyCode() {
        return this.keyCode;
    }

    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }

    public String getKeyName() {
        if (this.keyCode == Keyboard.KEY_NONE) {
            return "NONE";
        }
        String keyName = Keyboard.getKeyName(this.keyCode);
        return keyName != null ? keyName : "NONE";
    }

    public boolean isToggled() {
        return this.toggled;
    }

    public void toggle() {
        setToggled(!this.toggled);
    }

    public void setToggled(boolean toggled) {
        if (this.toggled == toggled) {
            return;
        }
        this.toggled = toggled;
        if (toggled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    /**
     * Called once after Client finishes initializing or loading config so
     * default-enabled modules register their listeners safely.
     */
    public final void syncInitialState() {
        if (this.toggled) {
            onEnable();
        }
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    public List<Setting<?>> getSettings() {
        return this.settingsView;
    }

    public boolean hasSettings() {
        return !this.settings.isEmpty();
    }

    public Setting<?> getSettingByName(String name) {
        for (int i = 0, size = this.settings.size(); i < size; i++) {
            Setting<?> s = this.settings.get(i);
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }

    protected static void subscribeEventBus() {
        // Convenience anchor for subclasses
        Client.getInstance().getEventBus();
    }
}
