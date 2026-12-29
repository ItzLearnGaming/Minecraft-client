package net.client.module.impl.visuals;

import net.client.module.Category;
import net.client.module.Module;
import net.client.module.setting.NumberSetting;
import org.lwjgl.input.Keyboard;

/**
 * Flicker-free Fullbright module.
 * Overrides the effective gamma inside {@code EntityRenderer.updateLightmap(float)}
 * without mutating {@code gameSettings.gammaSetting} or writing extreme values to options.txt.
 */
public class FullbrightModule extends Module {

    private final NumberSetting brightness = addSetting(
            new NumberSetting("Brightness", "Target gamma multiplier applied to the lightmap", 12.0D, 2.0D, 20.0D, 1.0D));

    public FullbrightModule() {
        super("Fullbright", "Overrides gamma for full visibility without flickering",
                Category.VISUALS, Keyboard.KEY_B, true);
    }

    @Override
    public void onEnable() {
        markLightmapDirty();
    }

    @Override
    public void onDisable() {
        markLightmapDirty();
    }

    public float getTargetGamma() {
        return this.brightness.getFloat();
    }

    private static void markLightmapDirty() {
        if (mc != null && mc.entityRenderer != null) {
            mc.entityRenderer.markLightmapDirty();
        }
    }
}
